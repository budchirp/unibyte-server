package dev.cankolay.unibyte.server.module.image.dto

import dev.cankolay.unibyte.server.module.image.entity.Image
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.time.Instant

data class CreateImageUploadRequest(
    @field:NotBlank
    val contentType: String,

    @field:Positive
    @field:Max(5 * 1024 * 1024)
    val contentLength: Long
)

data class ImageUploadDto(
    val uploadId: String,

    val uploadUrl: String,

    val method: String,

    val headers: Map<String, List<String>>,

    val expiresAt: Instant
)

data class ImageDto(
    val id: String,

    val url: String,

    val contentType: String,

    val contentLength: Long
)

fun Image.toDto(storage: ObjectStorage) = ImageDto(
    id = id,
    url = storage.url(publishedKey).toString(),
    contentType = contentType,
    contentLength = contentLength
)
