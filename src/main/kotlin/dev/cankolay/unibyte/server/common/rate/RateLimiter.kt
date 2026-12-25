package dev.cankolay.unibyte.server.common.rate

import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.properties.RateLimitProperties
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Service
class RateLimiter(
    private val repository: RateLimitRepository,
    private val properties: RateLimitProperties,
    private val clock: Clock
) {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun enforce(policy: RateLimitPolicy, key: String) {
        require(key.isNotBlank() && key.length <= MAX_KEY_LENGTH)

        val rule = properties.rule(policy = policy)
        require(rule.limit > 0 && !rule.window.isNegative && !rule.window.isZero)

        val now = clock.instant()
        repository.insertIfAbsent(
            key = key,
            now = OffsetDateTime.ofInstant(now, ZoneOffset.UTC)
        )

        val entry = repository.lockByKey(key = key) ?: throw RateLimitedException()

        if (entry.attempts > 0 && now.isBefore(entry.expiresAt)) {
            if (entry.attempts >= rule.limit) {
                throw RateLimitedException()
            }

            entry.attempts += 1
        } else {
            entry.attempts = 1
            entry.expiresAt = now.plus(rule.window)
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun reset(key: String) {
        repository.deleteByKey(key = key)
    }

    @Scheduled(fixedDelay = CLEANUP_INTERVAL_MILLIS)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun cleanup() {
        repository.deleteExpired(now = clock.instant())
    }

    private companion object {
        const val MAX_KEY_LENGTH = 512
        const val CLEANUP_INTERVAL_MILLIS = 10 * 60 * 1000L
    }
}
