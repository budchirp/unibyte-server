package dev.cankolay.unibyte.server.module.storage.image.service

import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.exception.FileTooLargeException
import dev.cankolay.unibyte.server.module.storage.exception.InvalidContentTypeException
import dev.cankolay.unibyte.server.module.storage.exception.ObjectChangedException
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.storage.image.entity.Image
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageState
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.entity.RetirementReason
import dev.cankolay.unibyte.server.module.storage.image.mapper.toDto
import dev.cankolay.unibyte.server.module.storage.image.repository.ImageRepository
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
    private val rateLimiter: RateLimiter,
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
        rateLimit(
            key = "image:initiate:global",
            limit = 100,
            window = Duration.ofHours(1)
        )
        rateLimit(
            key = "image:initiate:user:$ownerId",
            limit = 10,
            window = Duration.ofHours(1)
        )

        val type = normalize(type = contentType)

        if (type !in setOf("image/jpeg", "image/png", "image/webp")) {
            throw InvalidContentTypeException()
        }

        if (contentLength <= 0) {
            fail(status = HttpStatus.BAD_REQUEST, code = "invalid_request")
        }

        if (contentLength > MAX_SIZE) {
            throw FileTooLargeException()
        }

        targets.lock(ownerId = ownerId, target = target, targetId = targetId)

        pending(ownerId = ownerId, target = target, targetId = targetId).forEach {
            retire(image = it, reason = RetirementReason.SUPERSEDED)
        }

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
                expiresAt = clock.instant().plus(Ttl.IMAGE_UPLOAD)
            )
        )

        val signed = storage.presign(
            key = image.stagingKey,
            contentType = type,
            contentLength = contentLength,
            expiresAt = image.expiresAt
        )

        return ImageUploadDto(
            uploadId = id,
            uploadUrl = signed.url.toString(),
            method = "PUT",
            headers = signed.headers,
            expiresAt = signed.expiresAt
        )
    }

    @Transactional
    fun complete(
        ownerId: String,
        target: ImageTarget,
        targetId: String,
        uploadId: String
    ): ImageDto {
        rateLimit(
            key = "image:complete:global",
            limit = 200,
            window = Duration.ofHours(1)
        )
        rateLimit(
            key = "image:complete:user:$ownerId",
            limit = 20,
            window = Duration.ofHours(1)
        )

        val slot = targets.lock(ownerId = ownerId, target = target, targetId = targetId)
        val image = images.lockById(id = uploadId)
            ?: fail(status = HttpStatus.NOT_FOUND, code = "image_upload_not_found")

        if (image.ownerId != ownerId || image.target != target || image.targetId != targetId) {
            fail(status = HttpStatus.NOT_FOUND, code = "image_upload_not_found")
        }

        if (image.state == ImageState.ACTIVE && slot.current()?.id == image.id) {
            return image.toDto(storage = storage)
        }

        if (image.retirementReason == RetirementReason.EXPIRED ||
            (image.state == ImageState.PENDING && !clock.instant().isBefore(image.expiresAt))
        ) {
            fail(status = HttpStatus.GONE, code = "image_upload_expired")
        }

        if (image.state != ImageState.PENDING) {
            fail(status = HttpStatus.CONFLICT, code = "image_upload_inactive")
        }

        val metadata = storage.metadata(key = image.stagingKey)
            ?: fail(status = HttpStatus.CONFLICT, code = "image_upload_incomplete")

        if (metadata.contentLength != image.contentLength ||
            normalize(type = metadata.contentType.orEmpty()) != image.contentType
        ) {
            fail(status = HttpStatus.BAD_REQUEST, code = "image_metadata_mismatch")
        }

        try {
            storage.publish(
                source = image.stagingKey,
                destination = image.publishedKey,
                etag = metadata.etag,
                contentType = image.contentType
            )
        } catch (_: ObjectChangedException) {
            fail(status = HttpStatus.CONFLICT, code = "image_upload_changed")
        }

        slot.current()?.let { retire(image = it, reason = RetirementReason.REPLACED) }

        image.state = ImageState.ACTIVE
        image.cleanupAt = image.expiresAt.plus(Ttl.IMAGE_CLEANUP)
        slot.attach(image)

        return image.toDto(storage = storage)
    }

    @Transactional
    fun remove(ownerId: String, target: ImageTarget, targetId: String) {
        val slot = targets.lock(ownerId = ownerId, target = target, targetId = targetId)

        pending(ownerId = ownerId, target = target, targetId = targetId).forEach {
            retire(image = it, reason = RetirementReason.REMOVED)
        }

        slot.current()?.let { retire(image = it, reason = RetirementReason.REMOVED) }

        slot.attach(null)
    }

    private fun rateLimit(key: String, limit: Int, window: Duration) {
        if (!rateLimiter.check(key = key, limit = limit, window = window)) {
            throw RateLimitedException()
        }
    }

    private fun pending(ownerId: String, target: ImageTarget, targetId: String) =
        images.findAllByOwnerIdAndTargetAndTargetIdAndState(
            ownerId = ownerId,
            target = target,
            targetId = targetId,
            state = ImageState.PENDING
        )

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

        private fun fail(status: HttpStatus, code: String): Nothing =
            throw ApiException(status = status, code = code)
    }
}
