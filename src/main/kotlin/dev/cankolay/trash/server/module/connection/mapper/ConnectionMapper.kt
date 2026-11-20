package dev.cankolay.trash.server.module.connection.mapper

import dev.cankolay.trash.server.module.application.mapper.toDto
import dev.cankolay.trash.server.module.auth.mapper.toDto
import dev.cankolay.trash.server.module.connection.dto.ConnectionDto
import dev.cankolay.trash.server.module.connection.entity.Connection

import dev.cankolay.trash.server.module.storage.ObjectStorage

fun Connection.toDto(storage: ObjectStorage) = ConnectionDto(
    application = application.toDto(storage),
    token = token.toDto(),
    createdAt = createdAt
)
