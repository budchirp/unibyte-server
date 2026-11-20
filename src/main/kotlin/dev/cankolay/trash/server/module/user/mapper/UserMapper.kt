package dev.cankolay.trash.server.module.user.mapper

import dev.cankolay.trash.server.module.storage.ObjectStorage
import dev.cankolay.trash.server.module.user.dto.UserDto
import dev.cankolay.trash.server.module.user.dto.UserProfileDto
import dev.cankolay.trash.server.module.user.entity.User

fun User.toDto(storage: ObjectStorage) = UserDto(
    id = id,
    email = email,
    username = username,
    profile = profile.toDto(storage)
)

fun User.toProfileDto(storage: ObjectStorage) = UserProfileDto(
    username = username,
    profile = if (profile.public) profile.toDto(storage) else null
)

