package dev.cankolay.unibyte.server.module.auth.twofactor.service

import dev.cankolay.unibyte.server.common.model.UserAgent
import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.common.service.JwtService
import dev.cankolay.unibyte.server.common.util.PasswordHasher
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorChallenge
import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorMethodType
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.InvalidTwoFactorChallengeException
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.InvalidTwoFactorCodeException
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.InvalidTwoFactorTokenException
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.TwoFactorMethodNotFoundException
import dev.cankolay.unibyte.server.module.auth.twofactor.model.TwoFactorChallengeResult
import dev.cankolay.unibyte.server.module.auth.twofactor.repository.TwoFactorChallengeRepository
import dev.cankolay.unibyte.server.module.auth.twofactor.repository.TwoFactorMethodRepository
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.email.service.EmailComposer
import dev.cankolay.unibyte.server.module.session.service.SessionIssuer
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.SecureRandom
import java.time.Instant
import java.util.*

@Service
class TwoFactorLoginService(
    private val methodRepository: TwoFactorMethodRepository,
    private val challengeRepository: TwoFactorChallengeRepository,
    private val userRepository: UserRepository,
    private val tokenService: TwoFactorTokenService,
    private val jwtService: JwtService,
    private val totpService: TotpService,
    private val hasher: PasswordHasher,
    private val emailService: EmailService,
    private val emailComposer: EmailComposer,
    private val sessionIssuer: SessionIssuer,
    private val rateLimiter: RateLimiter
) {
    private val random = SecureRandom()

    @Transactional(readOnly = true)
    fun hasConfirmedMethods(userId: String): Boolean =
        methodRepository.existsByUserIdAndConfirmedAtIsNotNull(userId = userId)

    fun begin(userId: String): String =
        jwtService.generateTwoFactorToken(userId = userId)

    @Transactional
    fun issueChallenge(
        authorization: String?,
        methodId: String,
        ip: String
    ): TwoFactorChallengeResult {
        rateLimiter.enforce(
            policy = RateLimitPolicy.TWO_FACTOR_CHALLENGE_ADDRESS,
            key = "two-factor:challenge:address:$ip"
        )

        val pending = tokenService.pending(authorization = authorization)
        val pendingTokenId = pending.id ?: throw InvalidTwoFactorTokenException()

        rateLimiter.enforce(
            policy = RateLimitPolicy.TWO_FACTOR_CHALLENGE_PENDING,
            key = "two-factor:challenge:pending:$pendingTokenId"
        )

        val existing = challengeRepository.findByPendingTokenId(pendingTokenId = pendingTokenId)
        if (existing?.consumedAt != null) {
            throw InvalidTwoFactorTokenException()
        }

        val method = methodRepository.findByIdAndUserId(id = methodId, userId = pending.user)
            ?.takeIf { it.confirmedAt != null }
            ?: throw TwoFactorMethodNotFoundException()

        if (existing != null) {
            challengeRepository.delete(existing)
            challengeRepository.flush()
        }

        val expiresAt = Instant.now().plus(Ttl.TWO_FACTOR_CHALLENGE)
        val code = if (method.type == TwoFactorMethodType.EMAIL) generateCode() else null
        val challenge = try {
            challengeRepository.saveAndFlush(
                TwoFactorChallenge(
                    method = method,
                    pendingTokenId = pendingTokenId,
                    codeHash = code?.let { hasher.hash(password = it) },
                    expiresAt = expiresAt
                )
            )
        } catch (_: DataIntegrityViolationException) {
            throw InvalidTwoFactorTokenException()
        }

        if (code != null) {
            val user = method.user
            emailService.send(
                message = emailComposer.twoFactorCode(
                    to = user.email,
                    username = user.username,
                    code = code,
                    duration = Ttl.TWO_FACTOR_CHALLENGE
                )
            )
        }

        return TwoFactorChallengeResult(
            challengeId = challenge.id,
            type = method.type,
            expiresAt = expiresAt
        )
    }

    @Transactional(noRollbackFor = [InvalidTwoFactorCodeException::class])
    fun verify(
        authorization: String?,
        challengeId: String,
        code: String,
        ip: String,
        userAgent: UserAgent
    ): String {
        rateLimiter.enforce(
            policy = RateLimitPolicy.TWO_FACTOR_VERIFY_ADDRESS,
            key = "two-factor:verify:address:$ip"
        )

        val pending = tokenService.pending(authorization = authorization)
        val pendingTokenId = pending.id ?: throw InvalidTwoFactorTokenException()

        rateLimiter.enforce(
            policy = RateLimitPolicy.TWO_FACTOR_VERIFY_PENDING,
            key = "two-factor:verify:pending:$pendingTokenId"
        )

        val now = Instant.now()
        val challenge = challengeRepository.findByIdAndPendingTokenId(
            id = challengeId,
            pendingTokenId = pendingTokenId
        ) ?: throw InvalidTwoFactorChallengeException()

        if (challenge.consumedAt != null ||
            !challenge.expiresAt.isAfter(now) ||
            challenge.attempts >= MAX_ATTEMPTS
        ) {
            throw InvalidTwoFactorChallengeException()
        }

        val method = challenge.method
        if (method.confirmedAt == null || method.user.id != pending.user) {
            throw InvalidTwoFactorChallengeException()
        }

        val valid = when (method.type) {
            TwoFactorMethodType.TOTP -> method.secret?.let {
                totpService.verify(secret = it, code = code, instant = now)
            } ?: false

            TwoFactorMethodType.EMAIL -> challenge.codeHash?.let {
                hasher.matches(password = code, encoded = it)
            } ?: false
        }

        if (!valid) {
            challenge.attempts += 1
            challengeRepository.save(challenge)
            throw InvalidTwoFactorCodeException()
        }

        val consumed = challengeRepository.consume(
            id = challengeId,
            pendingTokenId = pendingTokenId,
            now = now
        )
        if (consumed != 1) {
            throw InvalidTwoFactorChallengeException()
        }

        val user = userRepository.findById(pending.user).orElseThrow { UserNotFoundException() }
        return sessionIssuer.issue(
            user = user,
            userAgent = userAgent,
            ip = ip
        )
    }

    private fun generateCode(): String =
        String.format(Locale.ROOT, "%06d", random.nextInt(CODE_MODULUS))

    private companion object {
        const val MAX_ATTEMPTS = 5
        const val CODE_MODULUS = 1_000_000
    }
}
