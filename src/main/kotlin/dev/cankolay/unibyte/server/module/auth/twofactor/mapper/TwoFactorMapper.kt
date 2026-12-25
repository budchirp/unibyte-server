package dev.cankolay.unibyte.server.module.auth.twofactor.mapper

import dev.cankolay.unibyte.server.module.auth.twofactor.dto.response.TwoFactorMethodDto
import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorMethod

fun TwoFactorMethod.toDto(): TwoFactorMethodDto =
    TwoFactorMethodDto(
        id = id,
        type = type
    )
