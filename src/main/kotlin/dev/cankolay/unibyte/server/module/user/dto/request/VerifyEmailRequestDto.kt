package dev.cankolay.unibyte.server.module.user.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class VerifyEmailRequestDto(
    @field:NotBlank
    @field:Size(max = 64)
    val token: String
)
