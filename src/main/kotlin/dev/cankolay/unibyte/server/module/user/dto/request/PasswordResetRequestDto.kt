package dev.cankolay.unibyte.server.module.user.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class PasswordResetRequestDto(
    @field:Email
    @field:NotBlank
    @field:Size(max = 255)
    val email: String
)
