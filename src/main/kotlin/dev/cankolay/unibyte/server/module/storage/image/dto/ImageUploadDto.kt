package dev.cankolay.unibyte.server.module.storage.image.dto

import java.time.Instant

data class ImageUploadDto(
    val uploadId: String,

    val uploadUrl: String,

    val method: String,

    val headers: Map<String, List<String>>,

    val expiresAt: Instant
)
