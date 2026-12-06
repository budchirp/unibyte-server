package dev.cankolay.unibyte.server.module.image.service

import dev.cankolay.unibyte.server.module.image.entity.ImageState
import dev.cankolay.unibyte.server.module.image.entity.RetirementReason
import dev.cankolay.unibyte.server.module.image.repository.ImageRepository
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock
import java.time.Duration

@Component
class ImageCleanup(
    private val images: ImageRepository,
    private val storage: ObjectStorage,
    private val clock: Clock,
    transactionManager: PlatformTransactionManager
) {
    private val transaction = TransactionTemplate(transactionManager)

    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(
        fixedDelayString = "\${storage.images.cleanup-delay-ms:60000}",
        initialDelayString = "\${storage.images.cleanup-initial-delay-ms:60000}"
    )
    fun run() {
        images.findCleanupIds(clock.instant(), PageRequest.of(0, 100)).forEach { id ->
            try {
                transaction.executeWithoutResult { cleanup(id) }
            } catch (e: Exception) {
                logger.warn("Could not clean up image {}", id, e)
            }
        }
    }

    private fun cleanup(id: String) {
        val image = images.lockById(id) ?: return
        val cleanupAt = image.cleanupAt ?: return
        val now = clock.instant()

        if (cleanupAt.isAfter(now)) {
            return
        }

        if (image.state == ImageState.PENDING) {
            image.state = ImageState.RETIRED
            image.retirementReason = RetirementReason.EXPIRED
        }

        if (image.state == ImageState.RETIRED) {
            storage.delete(image.publishedKey)
        }

        val stagingCleanupAt = image.expiresAt.plus(Duration.ofHours(1))

        if (now.isBefore(stagingCleanupAt)) {
            image.cleanupAt = stagingCleanupAt

            return
        }

        storage.delete(image.stagingKey)

        image.cleanupAt = null
    }
}
