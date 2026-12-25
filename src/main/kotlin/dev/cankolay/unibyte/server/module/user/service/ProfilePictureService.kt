package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.service.ImageService
import org.springframework.stereotype.Service

@Service
class ProfilePictureService(
    private val auth: AuthService,
    private val images: ImageService
) {
    fun initiate(contentType: String, contentLength: Long): ImageUploadDto {
        auth.validateSession()

        return images.initiate(
            ownerId = auth.id(),
            target = ImageTarget.PROFILE_PICTURE,
            targetId = auth.id(),
            contentType = contentType,
            contentLength = contentLength
        )
    }

    fun complete(uploadId: String): ImageDto {
        auth.validateSession()

        return images.complete(
            ownerId = auth.id(),
            target = ImageTarget.PROFILE_PICTURE,
            targetId = auth.id(),
            uploadId = uploadId
        )
    }

    fun delete() {
        auth.validateSession()

        images.remove(
            ownerId = auth.id(),
            target = ImageTarget.PROFILE_PICTURE,
            targetId = auth.id()
        )
    }
}
