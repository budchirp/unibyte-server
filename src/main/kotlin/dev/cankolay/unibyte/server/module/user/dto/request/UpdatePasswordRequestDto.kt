package dev.cankolay.unibyte.server.module.user.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdatePasswordRequestDto(
    @field:NotBlank
    @field:Size(max = 2048)
    val token: String,

    @field:NotBlank
    @field:Size(min = 8, max = 128)
    val password: String
)
