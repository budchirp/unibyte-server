package dev.cankolay.unibyte.server.module.auth.twofactor.service

import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.twofactor.repository.TwoFactorChallengeRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Component
class TwoFactorChallengeCleanup(
    private val challengeRepository: TwoFactorChallengeRepository,
    private val clock: Clock
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    fun run() {
        val cutoff = clock.instant().minus(Ttl.TWO_FACTOR_PENDING)
        val removed = challengeRepository.deleteAllByExpiresAtBefore(cutoff = cutoff)
        if (removed > 0) {
            logger.info("Removed {} expired two-factor challenges", removed)
        }
    }
}
