package dev.cankolay.unibyte.server.module.auth.twofactor.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class TwoFactorChallengeRequestDto(
    @field:NotBlank
    @field:Size(max = 36)
    val methodId: String
)
