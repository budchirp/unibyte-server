package dev.cankolay.unibyte.server.module.user.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ConfirmPasswordResetRequestDto(
    @field:NotBlank
    @field:Size(max = 64)
    val token: String,

    @field:NotBlank
    @field:Size(min = 8, max = 128)
    val password: String
)
