package dev.cankolay.unibyte.server.module.storage.image.dto

data class ImageDto(
    val id: String,

    val url: String,

    val contentType: String,

    val contentLength: Long
)
