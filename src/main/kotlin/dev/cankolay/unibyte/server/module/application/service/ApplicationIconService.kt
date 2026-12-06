package dev.cankolay.unibyte.server.module.application.service

import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.image.service.ImageService
import org.springframework.stereotype.Service

@Service
class ApplicationIconService(
    private val auth: AuthService,
    private val images: ImageService
) {
    fun initiate(applicationId: String, contentType: String, contentLength: Long): ImageUploadDto {
        auth.validateSession()

        return images.initiate(auth.id(), ImageTarget.APPLICATION_ICON, applicationId, contentType, contentLength)
    }

    fun complete(applicationId: String, uploadId: String): ImageDto {
        auth.validateSession()

        return images.complete(auth.id(), ImageTarget.APPLICATION_ICON, applicationId, uploadId)
    }

    fun delete(applicationId: String) {
        auth.validateSession()

        images.remove(auth.id(), ImageTarget.APPLICATION_ICON, applicationId)
    }
}
