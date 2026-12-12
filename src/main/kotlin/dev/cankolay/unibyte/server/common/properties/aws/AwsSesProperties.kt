package dev.cankolay.unibyte.server.common.properties.aws

data class AwsSesProperties(
    var fromAddress: String = "",
    var verificationUrl: String = "",
    var passwordResetUrl: String = ""
)
