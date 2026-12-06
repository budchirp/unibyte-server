package dev.cankolay.unibyte.server.module.storage

import java.net.URI
import java.time.Instant

interface ObjectStorage {
    fun presign(key: String, contentType: String, contentLength: Long, expiresAt: Instant): SignedUpload

    fun metadata(key: String): ObjectMetadata?

    fun publish(source: String, destination: String, etag: String, contentType: String)

    fun url(key: String): URI

    fun delete(key: String)
}

data class SignedUpload(
    val url: URI,

    val headers: Map<String, List<String>>,

    val expiresAt: Instant
)

data class ObjectMetadata(
    val contentType: String?,

    val contentLength: Long,

    val etag: String
)

class ObjectChangedException : RuntimeException()
