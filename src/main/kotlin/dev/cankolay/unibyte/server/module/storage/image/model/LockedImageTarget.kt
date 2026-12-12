package dev.cankolay.unibyte.server.module.storage.image.model

import dev.cankolay.unibyte.server.module.storage.image.entity.Image

class LockedImageTarget(
    val current: () -> Image?,
    val attach: (Image?) -> Unit
)
