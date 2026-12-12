package dev.cankolay.unibyte.server.common.properties.aws

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "app.aws")
data class AwsProperties(
    var accessKeyId: String? = null,
    var secretAccessKey: String? = null,
    var region: String = "",

    var s3: AwsS3Properties = AwsS3Properties(),
    var ses: AwsSesProperties = AwsSesProperties()
)
