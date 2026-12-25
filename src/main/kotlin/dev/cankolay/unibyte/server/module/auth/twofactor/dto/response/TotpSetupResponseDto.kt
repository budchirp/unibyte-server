package dev.cankolay.unibyte.server.module.auth.twofactor.dto.response

data class TotpSetupResponseDto(
    val methodId: String,
    val secret: String,
    val otpauthUri: String
)
