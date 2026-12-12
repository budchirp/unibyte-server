package dev.cankolay.unibyte.server.module.session.dto

import dev.cankolay.unibyte.server.module.auth.dto.TokenDto
import java.time.Instant

data class SessionDto(
    val token: TokenDto,

    val ip: String,
    val browser: String,

    val device: SessionDeviceDto,

    val createdAt: Instant?,
)
