package dev.cankolay.unibyte.server.module.storage.model

data class ObjectMetadata(
    val contentType: String?,

    val contentLength: Long,

    val etag: String
)
