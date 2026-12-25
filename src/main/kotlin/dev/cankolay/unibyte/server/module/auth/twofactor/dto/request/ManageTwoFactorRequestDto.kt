package dev.cankolay.unibyte.server.module.auth.twofactor.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ManageTwoFactorRequestDto(
    @field:NotBlank
    @field:Size(max = 2048)
    val token: String
)
