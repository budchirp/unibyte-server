package dev.cankolay.unibyte.server.module.storage

import dev.cankolay.unibyte.server.module.storage.model.ObjectMetadata
import dev.cankolay.unibyte.server.module.storage.model.SignedUpload
import java.net.URI
import java.time.Instant

interface ObjectStorage {
    fun presign(key: String, contentType: String, contentLength: Long, expiresAt: Instant): SignedUpload

    fun metadata(key: String): ObjectMetadata?

    fun publish(source: String, destination: String, etag: String, contentType: String)

    fun url(key: String): URI

    fun delete(key: String)
}
