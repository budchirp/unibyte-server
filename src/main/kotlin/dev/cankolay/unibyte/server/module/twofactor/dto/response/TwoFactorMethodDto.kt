package dev.cankolay.unibyte.server.module.twofactor.dto.response

import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethodType

data class TwoFactorMethodDto(
    val id: String,
    val type: TwoFactorMethodType
)
