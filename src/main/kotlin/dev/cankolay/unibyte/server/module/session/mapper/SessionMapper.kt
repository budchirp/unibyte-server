package dev.cankolay.unibyte.server.module.session.mapper

import dev.cankolay.unibyte.server.module.auth.mapper.toDto
import dev.cankolay.unibyte.server.module.session.dto.SessionDeviceDto
import dev.cankolay.unibyte.server.module.session.dto.SessionDto
import dev.cankolay.unibyte.server.module.session.dto.response.CreateSessionResponseDto
import dev.cankolay.unibyte.server.module.session.dto.response.TwoFactorSessionDto
import dev.cankolay.unibyte.server.module.session.entity.Session
import dev.cankolay.unibyte.server.module.session.model.SessionLoginResult

fun SessionLoginResult.toDto(): CreateSessionResponseDto =
    when (this) {
        is SessionLoginResult.Authenticated -> CreateSessionResponseDto(token = token)

        is SessionLoginResult.TwoFactorRequired -> CreateSessionResponseDto(
            twoFactor = TwoFactorSessionDto(
                required = true,
                token = pendingToken
            )
        )
    }

fun Session.toDto() = SessionDto(
    token = token.toDto(),
    ip = ip,
    browser = browser,
    device = SessionDeviceDto(
        name = device,
        platform = platform,
        os = os
    ),
    createdAt = createdAt
)
