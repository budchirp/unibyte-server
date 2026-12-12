package dev.cankolay.unibyte.server.module.application.mapper

import dev.cankolay.unibyte.server.module.application.dto.ApplicationDto
import dev.cankolay.unibyte.server.module.application.entity.Application
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.image.mapper.toDto

fun Application.toDto(storage: ObjectStorage) = ApplicationDto(
    id = id,
    name = name,
    description = description,
    icon = icon?.toDto(storage = storage),
    createdAt = createdAt
)
