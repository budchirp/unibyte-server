package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.user.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Clock

@Component
class UnverifiedUserCleanup(
    private val userRepository: UserRepository,
    private val userService: UserService,
    private val clock: Clock
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 3 * * *")
    fun run() {
        val cutoff = clock.instant().minus(Ttl.UNVERIFIED_ACCOUNT)

        userRepository.findAllByVerifiedAtIsNullAndCreatedAtBefore(createdAt = cutoff).forEach { user ->
            try {
                userService.deleteUnverified(userId = user.id)
            } catch (exception: Exception) {
                logger.warn("Could not delete unverified user {}", user.id, exception)
            }
        }
    }
}
