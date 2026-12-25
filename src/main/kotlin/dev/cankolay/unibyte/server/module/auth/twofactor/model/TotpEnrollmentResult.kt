package dev.cankolay.unibyte.server.module.auth.twofactor.model

data class TotpEnrollmentResult(
    val methodId: String,
    val secret: String,
    val otpauthUri: String
)
