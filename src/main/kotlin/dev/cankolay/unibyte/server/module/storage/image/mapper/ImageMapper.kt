package dev.cankolay.unibyte.server.module.storage.image.mapper

import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.entity.Image

fun Image.toDto(storage: ObjectStorage) = ImageDto(
    id = id,
    url = storage.url(key = publishedKey).toString(),
    contentType = contentType,
    contentLength = contentLength
)
