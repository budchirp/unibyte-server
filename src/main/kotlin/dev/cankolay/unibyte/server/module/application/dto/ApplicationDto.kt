package dev.cankolay.unibyte.server.module.application.dto

import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import java.time.Instant

data class ApplicationDto(
    val id: String,

    val name: String,
    val description: String,

    val icon: ImageDto?,

    val createdAt: Instant?
)
