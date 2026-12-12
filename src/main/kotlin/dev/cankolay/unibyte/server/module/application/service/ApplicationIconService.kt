package dev.cankolay.unibyte.server.module.application.service

import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.service.ImageService
import org.springframework.stereotype.Service

@Service
class ApplicationIconService(
    private val auth: AuthService,
    private val images: ImageService
) {
    fun initiate(applicationId: String, contentType: String, contentLength: Long): ImageUploadDto {
        auth.validateSession()

        return images.initiate(
            ownerId = auth.id(),
            target = ImageTarget.APPLICATION_ICON,
            targetId = applicationId,
            contentType = contentType,
            contentLength = contentLength
        )
    }

    fun complete(applicationId: String, uploadId: String): ImageDto {
        auth.validateSession()

        return images.complete(
            ownerId = auth.id(),
            target = ImageTarget.APPLICATION_ICON,
            targetId = applicationId,
            uploadId = uploadId
        )
    }

    fun delete(applicationId: String) {
        auth.validateSession()

        images.remove(
            ownerId = auth.id(),
            target = ImageTarget.APPLICATION_ICON,
            targetId = applicationId
        )
    }
}
