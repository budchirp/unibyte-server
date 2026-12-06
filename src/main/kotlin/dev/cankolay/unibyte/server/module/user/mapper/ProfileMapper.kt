package dev.cankolay.unibyte.server.module.user.mapper

import dev.cankolay.unibyte.server.module.image.dto.toDto
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.user.dto.ProfileDto
import dev.cankolay.unibyte.server.module.user.entity.Profile

fun Profile.toDto(storage: ObjectStorage) = ProfileDto(
    name = name,
    picture = picture?.toDto(storage),
    gender = gender?.value,
    `public` = `public`,
    dev = dev
)
