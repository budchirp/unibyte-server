package dev.cankolay.unibyte.server.module.image.service

import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.module.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.image.dto.toDto
import dev.cankolay.unibyte.server.module.image.entity.Image
import dev.cankolay.unibyte.server.module.image.entity.ImageState
import dev.cankolay.unibyte.server.module.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.image.entity.RetirementReason
import dev.cankolay.unibyte.server.module.image.repository.ImageRepository
import dev.cankolay.unibyte.server.module.storage.ObjectChangedException
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.exception.FileTooLargeException
import dev.cankolay.unibyte.server.module.storage.exception.InvalidContentTypeException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration
import java.util.*

@Service
class ImageService(
    private val images: ImageRepository,
    private val targets: ImageTargets,
    private val storage: ObjectStorage,
    private val clock: Clock
) {
    @Transactional
    fun initiate(
        ownerId: String,
        target: ImageTarget,
        targetId: String,
        contentType: String,
        contentLength: Long
    ): ImageUploadDto {
        val type = normalize(contentType)

        if (type !in setOf("image/jpeg", "image/png", "image/webp")) {
            throw InvalidContentTypeException()
        }

        if (contentLength <= 0) {
            fail(HttpStatus.BAD_REQUEST, "invalid_request")
        }

        if (contentLength > MAX_SIZE) {
            throw FileTooLargeException()
        }

        targets.lock(ownerId, target, targetId)

        pending(ownerId, target, targetId).forEach { retire(it, RetirementReason.SUPERSEDED) }

        val id = UUID.randomUUID().toString()
        val image = images.save(
            Image(
                id = id,
                ownerId = ownerId,
                target = target,
                targetId = targetId,
                stagingKey = "temporary/images/$id",
                publishedKey = "images/$id",
                contentType = type,
                contentLength = contentLength,
                expiresAt = clock.instant().plus(Duration.ofMinutes(15))
            )
        )

        val signed = storage.presign(image.stagingKey, type, contentLength, image.expiresAt)

        return ImageUploadDto(id, signed.url.toString(), "PUT", signed.headers, signed.expiresAt)
    }

    @Transactional
    fun complete(
        ownerId: String,
        target: ImageTarget,
        targetId: String,
        uploadId: String
    ): ImageDto {
        val slot = targets.lock(ownerId, target, targetId)
        val image = images.lockById(uploadId) ?: fail(HttpStatus.NOT_FOUND, "image_upload_not_found")

        if (image.ownerId != ownerId || image.target != target || image.targetId != targetId) {
            fail(HttpStatus.NOT_FOUND, "image_upload_not_found")
        }

        if (image.state == ImageState.ACTIVE && slot.current()?.id == image.id) {
            return image.toDto(storage)
        }

        if (image.retirementReason == RetirementReason.EXPIRED ||
            (image.state == ImageState.PENDING && !clock.instant().isBefore(image.expiresAt))
        ) {
            fail(HttpStatus.GONE, "image_upload_expired")
        }

        if (image.state != ImageState.PENDING) {
            fail(HttpStatus.CONFLICT, "image_upload_inactive")
        }

        val metadata = storage.metadata(image.stagingKey) ?: fail(HttpStatus.CONFLICT, "image_upload_incomplete")

        if (metadata.contentLength != image.contentLength || normalize(metadata.contentType.orEmpty()) != image.contentType) {
            fail(HttpStatus.BAD_REQUEST, "image_metadata_mismatch")
        }

        try {
            storage.publish(image.stagingKey, image.publishedKey, metadata.etag, image.contentType)
        } catch (_: ObjectChangedException) {
            fail(HttpStatus.CONFLICT, "image_upload_changed")
        }

        slot.current()?.let { retire(it, RetirementReason.REPLACED) }

        image.state = ImageState.ACTIVE
        image.cleanupAt = image.expiresAt.plus(Duration.ofHours(1))
        slot.attach(image)

        return image.toDto(storage)
    }

    @Transactional
    fun remove(ownerId: String, target: ImageTarget, targetId: String) {
        val slot = targets.lock(ownerId, target, targetId)

        pending(ownerId, target, targetId).forEach { retire(it, RetirementReason.REMOVED) }

        slot.current()?.let { retire(it, RetirementReason.REMOVED) }

        slot.attach(null)
    }

    private fun pending(ownerId: String, target: ImageTarget, targetId: String) =
        images.findAllByOwnerIdAndTargetAndTargetIdAndState(ownerId, target, targetId, ImageState.PENDING)

    private fun retire(image: Image, reason: RetirementReason) {
        if (image.state == ImageState.RETIRED) {
            return
        }

        image.state = ImageState.RETIRED
        image.retirementReason = reason

        image.cleanupAt = clock.instant()
    }

    companion object {
        const val MAX_SIZE = 5L * 1024 * 1024

        fun normalize(type: String): String {
            val normalized = type.trim().lowercase(Locale.ROOT)

            return if (normalized == "image/jpg") "image/jpeg" else normalized
        }

        private fun fail(status: HttpStatus, code: String): Nothing = throw ApiException(status, code, code)
    }
}
