package dev.cankolay.unibyte.server.module.twofactor.dto.response

import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethodType
import java.time.Instant

data class TwoFactorChallengeResponseDto(
    val challengeId: String,
    val type: TwoFactorMethodType,
    val expiresAt: Instant
)
