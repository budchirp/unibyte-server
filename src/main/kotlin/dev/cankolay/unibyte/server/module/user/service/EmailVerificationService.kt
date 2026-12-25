package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.email.service.EmailComposer
import dev.cankolay.unibyte.server.module.user.entity.User
import dev.cankolay.unibyte.server.module.user.exception.InvalidEmailVerificationTokenException
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class EmailVerificationService(
    private val userRepository: UserRepository,
    private val tokenService: TokenService,
    private val emailService: EmailService,
    private val emailComposer: EmailComposer,
    private val auth: AuthService,
    private val rateLimiter: RateLimiter
) {
    @Transactional
    fun send(user: User) {
        val token = tokenService.replaceOwned(
            type = TokenType.EMAIL,
            ownerId = user.id,
            expiresAt = Instant.now().plus(Ttl.EMAIL_VERIFICATION)
        )

        emailService.send(
            message = emailComposer.verification(
                to = user.email,
                username = user.username,
                token = token.id
            )
        )
    }

    @Transactional
    fun resend(ip: String) {
        auth.validateSession()
        val user = auth.user()

        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_VERIFICATION_RESEND_ADDRESS,
            key = "email-verification:resend:address:$ip"
        )

        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_VERIFICATION_RESEND_USER,
            key = "email-verification:resend:user:${user.id}"
        )

        if (user.verifiedAt != null) return

        send(user = user)
    }

    @Transactional
    fun verify(tokenId: String, ip: String) {
        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_VERIFICATION_ADDRESS,
            key = "email-verification:verify:address:$ip"
        )

        val token = tokenService.findOwned(id = tokenId, type = TokenType.EMAIL)
            ?: throw InvalidEmailVerificationTokenException()
        val ownerId = token.ownerId ?: throw InvalidEmailVerificationTokenException()

        if (!tokenService.consume(id = tokenId, type = TokenType.EMAIL, now = Instant.now())) {
            throw InvalidEmailVerificationTokenException()
        }

        val user = userRepository.findById(ownerId).orElseThrow { UserNotFoundException() }
        if (user.verifiedAt == null) user.verifiedAt = Instant.now()
    }
}
