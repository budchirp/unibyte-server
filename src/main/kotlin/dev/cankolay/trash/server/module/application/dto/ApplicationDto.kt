package dev.cankolay.trash.server.module.application.dto

import dev.cankolay.trash.server.module.image.dto.ImageDto
import java.time.Instant

data class ApplicationDto(
    val id: String,

    val name: String,
    val description: String,

    val icon: ImageDto?,

    val createdAt: Instant?
)
