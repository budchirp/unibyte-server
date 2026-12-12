package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.exception.TokenNotFoundException
import dev.cankolay.unibyte.server.module.auth.repository.TokenRepository
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.user.entity.User
import dev.cankolay.unibyte.server.module.user.exception.InvalidEmailVerificationTokenException
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant

@Service
class EmailVerificationService(
    private val userRepository: UserRepository,
    private val tokenService: TokenService,
    private val tokenRepository: TokenRepository,
    private val emailService: EmailService,
    private val auth: AuthService,
    private val rateLimiter: RateLimiter
) {
    @Transactional
    fun send(user: User) {
        tokenRepository.deleteAllByOwnerIdAndType(ownerId = user.id, type = TokenType.EMAIL)

        val token = tokenService.createVerification(
            ownerId = user.id,
            expiresAt = Instant.now().plus(Ttl.EMAIL_VERIFICATION)
        )

        emailService.sendVerification(to = user.email, username = user.username, token = token.id)
    }

    @Transactional
    fun resend(ip: String) {
        auth.validateSession()
        val user = auth.user()

        if (user.verifiedAt != null) return

        if (!rateLimiter.check(key = "email-resend:ip:$ip", limit = 10, window = Duration.ofHours(1))) {
            throw RateLimitedException()
        }

        if (!rateLimiter.check(key = "email-resend:user:${user.id}", limit = 3, window = Duration.ofHours(1))) {
            throw RateLimitedException()
        }

        send(user = user)
    }

    @Transactional
    fun verify(tokenId: String, ip: String) {
        if (!rateLimiter.check(key = "email-verify:$ip", limit = 10)) {
            throw RateLimitedException()
        }

        val token = try {
            tokenService.get(id = tokenId)
        } catch (_: TokenNotFoundException) {
            throw InvalidEmailVerificationTokenException()
        }

        val ownerId = token.ownerId
        if (token.type != TokenType.EMAIL || ownerId == null || token.expiresAt.isBefore(Instant.now())) {
            throw InvalidEmailVerificationTokenException()
        }

        if (!tokenService.consumeVerification(id = tokenId, now = Instant.now())) {
            throw InvalidEmailVerificationTokenException()
        }

        val user = userRepository.findById(ownerId).orElseThrow { UserNotFoundException() }
        if (user.verifiedAt == null) user.verifiedAt = Instant.now()
    }
}
