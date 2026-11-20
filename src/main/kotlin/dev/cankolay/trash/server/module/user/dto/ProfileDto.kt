package dev.cankolay.trash.server.module.user.dto

import dev.cankolay.trash.server.module.image.dto.ImageDto

data class ProfileDto(
    val name: String?,
    val picture: ImageDto?,
    val gender: String?,
    val `public`: Boolean,
    val dev: Boolean
)
