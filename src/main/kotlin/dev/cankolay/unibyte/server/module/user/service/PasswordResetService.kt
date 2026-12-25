package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.common.util.PasswordHasher
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.email.service.EmailComposer
import dev.cankolay.unibyte.server.module.security.service.SecurityTokenService
import dev.cankolay.unibyte.server.module.session.repository.SessionRepository
import dev.cankolay.unibyte.server.module.user.exception.InvalidPasswordResetTokenException
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class PasswordResetService(
    private val userRepository: UserRepository,
    private val tokenService: TokenService,
    private val emailService: EmailService,
    private val emailComposer: EmailComposer,
    private val securityTokenService: SecurityTokenService,
    private val sessionRepository: SessionRepository,
    private val hasher: PasswordHasher,
    private val auth: AuthService,
    private val rateLimiter: RateLimiter
) {
    @Transactional
    fun requestReset(email: String, ip: String) {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)

        rateLimiter.enforce(
            policy = RateLimitPolicy.PASSWORD_RESET_REQUEST_ADDRESS,
            key = "password-reset:request:address:$ip"
        )

        rateLimiter.enforce(
            policy = RateLimitPolicy.PASSWORD_RESET_REQUEST_EMAIL,
            key = "password-reset:request:email:$normalizedEmail"
        )

        val user = userRepository.findByEmailIgnoreCase(email = normalizedEmail) ?: return

        val token = tokenService.replaceOwned(
            type = TokenType.PASSWORD_RESET,
            ownerId = user.id,
            expiresAt = Instant.now().plus(Ttl.PASSWORD_RESET)
        )

        emailService.send(
            message = emailComposer.passwordReset(
                to = user.email,
                username = user.username,
                token = token.id
            )
        )
    }

    @Transactional
    fun confirmReset(tokenId: String, password: String, ip: String) {
        rateLimiter.enforce(
            policy = RateLimitPolicy.PASSWORD_RESET_CONFIRM_ADDRESS,
            key = "password-reset:confirm:address:$ip"
        )

        val token = tokenService.findOwned(id = tokenId, type = TokenType.PASSWORD_RESET)
            ?: throw InvalidPasswordResetTokenException()
        val ownerId = token.ownerId ?: throw InvalidPasswordResetTokenException()

        if (!tokenService.consume(id = tokenId, type = TokenType.PASSWORD_RESET, now = Instant.now())) {
            throw InvalidPasswordResetTokenException()
        }

        replacePassword(userId = ownerId, password = password)
    }

    @Transactional
    fun updatePassword(securityToken: String, password: String) {
        securityTokenService.consume(jwt = securityToken)
        replacePassword(userId = auth.id(), password = password)
    }

    private fun replacePassword(userId: String, password: String) {
        val user = userRepository.findById(userId).orElseThrow { UserNotFoundException() }

        user.password = hasher.hash(password = password)

        tokenService.deleteOwned(type = TokenType.PASSWORD_RESET, ownerId = user.id)
        tokenService.deleteOwned(type = TokenType.SECURITY, ownerId = user.id)
        sessionRepository.deleteAll(sessionRepository.findAllByUserId(userId = user.id))
    }
}
