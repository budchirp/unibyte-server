package dev.cankolay.unibyte.server.module.user.dto

import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto

data class ProfileDto(
    val name: String?,
    val picture: ImageDto?,
    val gender: String?,
    val `public`: Boolean,
    val dev: Boolean
)
