package dev.cankolay.trash.server.module.user.mapper

import dev.cankolay.trash.server.module.image.dto.toDto
import dev.cankolay.trash.server.module.storage.ObjectStorage
import dev.cankolay.trash.server.module.user.dto.ProfileDto
import dev.cankolay.trash.server.module.user.entity.Profile

fun Profile.toDto(storage: ObjectStorage) = ProfileDto(
    name = name,
    picture = picture?.toDto(storage),
    gender = gender?.value,
    `public` = `public`,
    dev = dev
)
