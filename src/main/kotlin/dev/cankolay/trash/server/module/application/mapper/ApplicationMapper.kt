package dev.cankolay.trash.server.module.application.mapper

import dev.cankolay.trash.server.module.application.dto.ApplicationDto
import dev.cankolay.trash.server.module.application.entity.Application
import dev.cankolay.trash.server.module.image.dto.toDto
import dev.cankolay.trash.server.module.storage.ObjectStorage

fun Application.toDto(storage: ObjectStorage) = ApplicationDto(
    id = id,
    name = name,
    description = description,
    icon = icon?.toDto(storage),
    createdAt = createdAt
)
