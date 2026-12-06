package dev.cankolay.unibyte.server.module.storage.s3

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI

@ConfigurationProperties(prefix = "storage.s3")
data class S3Properties(
    var accessKeyId: String? = null,
    var secretAccessKey: String? = null,

    var bucket: String = "",
    var region: String = "",

    var endpoint: URI? = null,
    var publicBaseUrl: URI? = null
)
