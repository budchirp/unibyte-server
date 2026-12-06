package dev.cankolay.unibyte.server.module.application.mapper

import dev.cankolay.unibyte.server.module.application.dto.ApplicationDto
import dev.cankolay.unibyte.server.module.application.entity.Application
import dev.cankolay.unibyte.server.module.image.dto.toDto
import dev.cankolay.unibyte.server.module.storage.ObjectStorage

fun Application.toDto(storage: ObjectStorage) = ApplicationDto(
    id = id,
    name = name,
    description = description,
    icon = icon?.toDto(storage),
    createdAt = createdAt
)
