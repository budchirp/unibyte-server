package dev.cankolay.unibyte.server.module.user.mapper

import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.user.dto.UserDto
import dev.cankolay.unibyte.server.module.user.dto.UserProfileDto
import dev.cankolay.unibyte.server.module.user.entity.User

fun User.toDto(storage: ObjectStorage) = UserDto(
    id = id,
    email = email,
    verified = verifiedAt != null,
    username = username,
    profile = profile.toDto(storage = storage)
)

fun User.toProfileDto(storage: ObjectStorage) = UserProfileDto(
    username = username,
    profile = if (profile.public) profile.toDto(storage = storage) else null
)

