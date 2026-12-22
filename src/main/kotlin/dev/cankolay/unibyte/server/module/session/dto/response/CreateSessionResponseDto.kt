package dev.cankolay.unibyte.server.module.session.dto.response

data class CreateSessionResponseDto(
    val token: String? = null,
    val twoFactor: TwoFactorSessionDto = TwoFactorSessionDto()
)
