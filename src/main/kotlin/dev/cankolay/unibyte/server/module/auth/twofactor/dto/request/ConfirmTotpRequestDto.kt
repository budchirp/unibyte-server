package dev.cankolay.unibyte.server.module.auth.twofactor.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class ConfirmTotpRequestDto(
    @field:NotBlank
    @field:Size(max = 36)
    val methodId: String,

    @field:NotBlank
    @field:Pattern(regexp = "^\\d{6}$")
    val code: String
)
