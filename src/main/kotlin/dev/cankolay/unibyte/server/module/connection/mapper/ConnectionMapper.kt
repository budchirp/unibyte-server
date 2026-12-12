package dev.cankolay.unibyte.server.module.connection.mapper

import dev.cankolay.unibyte.server.module.application.mapper.toDto
import dev.cankolay.unibyte.server.module.auth.mapper.toDto
import dev.cankolay.unibyte.server.module.connection.dto.ConnectionDto
import dev.cankolay.unibyte.server.module.connection.entity.Connection

import dev.cankolay.unibyte.server.module.storage.ObjectStorage

fun Connection.toDto(storage: ObjectStorage) = ConnectionDto(
    application = application.toDto(storage = storage),
    token = token.toDto(),
    createdAt = createdAt
)
