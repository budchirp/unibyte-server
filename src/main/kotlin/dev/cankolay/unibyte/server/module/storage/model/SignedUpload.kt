package dev.cankolay.unibyte.server.module.storage.model

import java.net.URI
import java.time.Instant

data class SignedUpload(
    val url: URI,

    val headers: Map<String, List<String>>,

    val expiresAt: Instant
)
