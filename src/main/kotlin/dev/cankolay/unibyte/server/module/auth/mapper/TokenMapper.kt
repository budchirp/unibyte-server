package dev.cankolay.unibyte.server.module.auth.mapper

import dev.cankolay.unibyte.server.module.auth.dto.TokenDto
import dev.cankolay.unibyte.server.module.auth.entity.Token

fun Token.toDto() = TokenDto(
    id = id,
    expiresAt = expiresAt,
    permissions = permissions.sorted()
)
