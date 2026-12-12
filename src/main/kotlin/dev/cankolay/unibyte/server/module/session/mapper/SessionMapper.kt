package dev.cankolay.unibyte.server.module.session.mapper

import dev.cankolay.unibyte.server.module.auth.mapper.toDto
import dev.cankolay.unibyte.server.module.session.dto.SessionDeviceDto
import dev.cankolay.unibyte.server.module.session.dto.SessionDto
import dev.cankolay.unibyte.server.module.session.entity.Session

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
