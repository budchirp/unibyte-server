package dev.cankolay.unibyte.server.module.storage.image.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class CreateImageUploadRequestDto(
    @field:NotBlank
    @field:Size(max = 255)
    val contentType: String,

    @field:Positive
    @field:Max(5 * 1024 * 1024)
    val contentLength: Long
)
