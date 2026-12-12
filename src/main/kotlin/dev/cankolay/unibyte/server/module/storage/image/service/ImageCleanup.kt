package dev.cankolay.unibyte.server.module.storage.image.service

import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageState
import dev.cankolay.unibyte.server.module.storage.image.entity.RetirementReason
import dev.cankolay.unibyte.server.module.storage.image.repository.ImageRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock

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
        fixedDelayString = "#{@imageProperties.cleanupDelay.toMillis()}",
        initialDelayString = "#{@imageProperties.cleanupInitialDelay.toMillis()}"
    )
    fun run() {
        images.findCleanupIds(
            now = clock.instant(),
            pageable = PageRequest.of(0, 100)
        ).forEach { id ->
            try {
                transaction.executeWithoutResult { cleanup(id = id) }
            } catch (e: Exception) {
                logger.warn("Could not clean up image {}", id, e)
            }
        }
    }

    private fun cleanup(id: String) {
        val image = images.lockById(id = id) ?: return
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
            storage.delete(key = image.publishedKey)
        }

        val stagingCleanupAt = image.expiresAt.plus(Ttl.IMAGE_CLEANUP)

        if (now.isBefore(stagingCleanupAt)) {
            image.cleanupAt = stagingCleanupAt

            return
        }

        storage.delete(key = image.stagingKey)

        image.cleanupAt = null
    }
}
