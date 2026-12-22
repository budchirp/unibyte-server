package dev.cankolay.unibyte.server.module.twofactor.model

import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethodType
import java.time.Instant

data class TwoFactorChallengeResult(
    val challengeId: String,
    val type: TwoFactorMethodType,
    val expiresAt: Instant
)
