package dev.cankolay.unibyte.server.module.auth.twofactor.dto.response

import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorMethodType

data class TwoFactorMethodDto(
    val id: String,
    val type: TwoFactorMethodType
)
