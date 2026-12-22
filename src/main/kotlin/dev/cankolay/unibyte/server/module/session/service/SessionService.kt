package dev.cankolay.unibyte.server.module.session.service

import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.model.UserAgent
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.common.util.Encryptor
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.session.entity.Session
import dev.cankolay.unibyte.server.module.session.exception.InvalidCredentialsException
import dev.cankolay.unibyte.server.module.session.exception.SessionNotFoundException
import dev.cankolay.unibyte.server.module.session.model.SessionLoginResult
import dev.cankolay.unibyte.server.module.session.repository.SessionRepository
import dev.cankolay.unibyte.server.module.twofactor.service.TwoFactorLoginService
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
    private val encryptor: Encryptor,
    private val rateLimiter: RateLimiter
) {
    @Transactional
    fun create(userAgent: UserAgent, ip: String, email: String, password: String): SessionLoginResult {
        val key = "login:$ip:${email.trim().lowercase(Locale.ROOT)}"
        if (!rateLimiter.check(key = key)) {
            throw RateLimitedException()
        }

        val user = userRepository.findByEmail(email = email)

        if (!encryptor.check(password = password, encrypted = user?.password)) {
            throw InvalidCredentialsException()
        }

        val authenticatedUser = user ?: throw InvalidCredentialsException()

        rateLimiter.reset(key = key)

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
    fun getAll(): List<Session> = sessionRepository.findAllByUserId(userId = auth.id())

    @Transactional(readOnly = true)
    fun get(tokenId: String): Session =
        sessionRepository.findByTokenIdAndUserId(tokenId = tokenId, userId = auth.id())
            ?: throw SessionNotFoundException()

    @Transactional(readOnly = true)
    fun get(): Session = get(tokenId = auth.token().id)

    @Transactional
    fun delete(tokenId: String) {
        sessionRepository.delete(get(tokenId = tokenId))
    }

    @Transactional
    fun delete() = delete(tokenId = auth.token().id)
}
