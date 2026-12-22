package dev.cankolay.unibyte.server.module.twofactor.service

import dev.cankolay.unibyte.server.module.twofactor.repository.TwoFactorChallengeRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Component
class TwoFactorChallengeCleanup(
    private val challengeRepository: TwoFactorChallengeRepository
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    fun run() {
        val removed = challengeRepository.deleteAllByExpiresAtBefore(cutoff = Instant.now())
        if (removed > 0) {
            logger.info("Removed {} expired two-factor challenges", removed)
        }
    }
}
