package dev.cankolay.unibyte.server.module.twofactor.mapper

import dev.cankolay.unibyte.server.module.twofactor.dto.response.TwoFactorMethodDto
import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethod

fun TwoFactorMethod.toDto(): TwoFactorMethodDto =
    TwoFactorMethodDto(
        id = id,
        type = type
    )
