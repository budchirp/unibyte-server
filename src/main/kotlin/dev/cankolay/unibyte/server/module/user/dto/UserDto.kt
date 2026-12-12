package dev.cankolay.unibyte.server.module.user.dto

data class UserDto(
    val id: String,

    val email: String,
    val verified: Boolean,
    val username: String,

    val profile: ProfileDto
)