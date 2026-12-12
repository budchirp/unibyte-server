package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.common.util.Encryptor
import dev.cankolay.unibyte.server.module.application.repository.ApplicationRepository
import dev.cankolay.unibyte.server.module.auth.repository.TokenRepository
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.connection.repository.ConnectionRepository
import dev.cankolay.unibyte.server.module.security.service.SecurityTokenService
import dev.cankolay.unibyte.server.module.session.repository.SessionRepository
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.service.ImageService
import dev.cankolay.unibyte.server.module.storage.image.service.ImageTargets
import dev.cankolay.unibyte.server.module.user.entity.Profile
import dev.cankolay.unibyte.server.module.user.entity.User
import dev.cankolay.unibyte.server.module.user.exception.UserExistsException
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.util.*

@Service
class UserService(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val connectionRepository: ConnectionRepository,
    private val applicationRepository: ApplicationRepository,
    private val auth: AuthService,
    private val encryptor: Encryptor,
    private val securityTokenService: SecurityTokenService,
    private val rateLimiter: RateLimiter,
    private val images: ImageService,
    private val imageTargets: ImageTargets,
    private val emailVerificationService: EmailVerificationService,
    private val tokenRepository: TokenRepository
) {
    @Transactional
    fun create(email: String, username: String, password: String, ip: String = "unknown"): User {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)

        if (!rateLimiter.check(
                key = "registration:ip:$ip",
                limit = 5,
                window = Duration.ofHours(1)
            )
        ) {
            throw RateLimitedException()
        }

        if (!rateLimiter.check(
                key = "registration:email:$normalizedEmail",
                limit = 3,
                window = Duration.ofDays(1)
            )
        ) {
            throw RateLimitedException()
        }

        if (userRepository.existsByEmailOrUsername(email = email, username = username)) {
            throw UserExistsException()
        }

        val user = userRepository.save(
            User(
                email = email,
                username = username,
                password = encryptor.encrypt(password = password),
                profile = Profile()
            )
        )

        emailVerificationService.send(user = user)

        return user
    }

    @Transactional(readOnly = true)
    fun get(): User = auth.user()

    @Transactional(readOnly = true)
    fun getByUsername(username: String): User {
        val cleanUsername = username.removePrefix("@")
        return userRepository.findByUsername(username = cleanUsername)
            ?: userRepository.findById(username).orElseThrow { UserNotFoundException() }
    }

    @Transactional
    fun delete(securityToken: String) {
        auth.validateSession()
        securityTokenService.consume(jwt = securityToken)
        remove(user = imageTargets.lockOwner(ownerId = auth.id()))
    }

    @Transactional
    fun deleteUnverified(userId: String) {
        val user = imageTargets.lockOwner(ownerId = userId)
        if (user.verifiedAt == null) remove(user = user)
    }

    private fun remove(user: User) {
        sessionRepository.deleteAll(sessionRepository.findAllByUserId(userId = user.id))
        connectionRepository.deleteAll(connectionRepository.findAllByUserId(userId = user.id))
        connectionRepository.deleteAll(connectionRepository.findAllByApplicationOwnerId(ownerId = user.id))

        sessionRepository.flush()
        connectionRepository.flush()

        applicationRepository.findAllByOwnerId(ownerId = user.id).sortedBy { it.id }.forEach {
            images.remove(
                ownerId = user.id,
                target = ImageTarget.APPLICATION_ICON,
                targetId = it.id
            )
        }
        applicationRepository.deleteAllByOwnerId(ownerId = user.id)

        images.remove(
            ownerId = user.id,
            target = ImageTarget.PROFILE_PICTURE,
            targetId = user.id
        )

        tokenRepository.deleteAllByOwnerId(ownerId = user.id)

        userRepository.delete(user)
    }
}
