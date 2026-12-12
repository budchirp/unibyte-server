package dev.cankolay.unibyte.server.common.properties.aws

import java.net.URI

data class AwsS3Properties(
    var bucket: String = "",

    var endpoint: URI? = null,
    var publicBaseUrl: URI? = null
)
