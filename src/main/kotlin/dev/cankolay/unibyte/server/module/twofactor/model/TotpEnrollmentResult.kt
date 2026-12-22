package dev.cankolay.unibyte.server.module.twofactor.model

data class TotpEnrollmentResult(
    val methodId: String,
    val secret: String,
    val otpauthUri: String
)
