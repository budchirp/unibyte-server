package dev.cankolay.unibyte.server.module.storage.image.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class CreateImageUploadRequestDto(
    @field:NotBlank
    val contentType: String,

    @field:Positive
    @field:Max(5 * 1024 * 1024)
    val contentLength: Long
)
