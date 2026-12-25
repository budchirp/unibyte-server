package dev.cankolay.unibyte.server.module.session.service

import dev.cankolay.unibyte.server.common.model.UserAgent
import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.common.util.PasswordHasher
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.twofactor.service.TwoFactorLoginService
import dev.cankolay.unibyte.server.module.session.entity.Session
import dev.cankolay.unibyte.server.module.session.exception.InvalidCredentialsException
import dev.cankolay.unibyte.server.module.session.exception.SessionNotFoundException
import dev.cankolay.unibyte.server.module.session.model.SessionLoginResult
import dev.cankolay.unibyte.server.module.session.repository.SessionRepository
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class SessionService(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val sessionIssuer: SessionIssuer,
    private val twoFactorLoginService: TwoFactorLoginService,
    private val auth: AuthService,
    private val hasher: PasswordHasher,
    private val rateLimiter: RateLimiter
) {
    @Transactional
    fun create(userAgent: UserAgent, ip: String, email: String, password: String): SessionLoginResult {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val emailKey = "login:email:$normalizedEmail"

        rateLimiter.enforce(
            policy = RateLimitPolicy.LOGIN_ADDRESS,
            key = "login:address:$ip"
        )

        rateLimiter.enforce(
            policy = RateLimitPolicy.LOGIN_EMAIL,
            key = emailKey
        )

        val user = userRepository.findByEmailIgnoreCase(email = normalizedEmail)

        if (!hasher.matches(password = password, encoded = user?.password)) {
            throw InvalidCredentialsException()
        }

        val authenticatedUser = user ?: throw InvalidCredentialsException()

        rateLimiter.reset(key = emailKey)

        if (twoFactorLoginService.hasConfirmedMethods(userId = authenticatedUser.id)) {
            return SessionLoginResult.TwoFactorRequired(
                pendingToken = twoFactorLoginService.begin(userId = authenticatedUser.id)
            )
        }

        return SessionLoginResult.Authenticated(
            token = sessionIssuer.issue(
                user = authenticatedUser,
                userAgent = userAgent,
                ip = ip
            )
        )
    }

    @Transactional(readOnly = true)
    fun getAll(): List<Session> {
        auth.validateSession()
        return sessionRepository.findAllByUserId(userId = auth.id())
    }

    @Transactional(readOnly = true)
    fun get(tokenId: String): Session {
        auth.validateSession()
        return sessionRepository.findByTokenIdAndUserId(tokenId = tokenId, userId = auth.id())
            ?: throw SessionNotFoundException()
    }

    @Transactional(readOnly = true)
    fun get(): Session {
        auth.validateSession()
        return get(tokenId = auth.token().id)
    }

    @Transactional
    fun delete(tokenId: String) {
        auth.validateSession()
        sessionRepository.delete(get(tokenId = tokenId))
    }

    @Transactional
    fun delete() {
        auth.validateSession()
        delete(tokenId = auth.token().id)
    }
}
