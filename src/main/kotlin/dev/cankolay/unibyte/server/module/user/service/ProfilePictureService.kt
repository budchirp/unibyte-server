package dev.cankolay.unibyte.server.module.user.service

import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.image.service.ImageService
import org.springframework.stereotype.Service

@Service
class ProfilePictureService(
    private val auth: AuthService,
    private val images: ImageService
) {
    fun initiate(contentType: String, contentLength: Long) =
        images.initiate(auth.id(), ImageTarget.PROFILE_PICTURE, auth.id(), contentType, contentLength)

    fun complete(uploadId: String) = images.complete(auth.id(), ImageTarget.PROFILE_PICTURE, auth.id(), uploadId)

    fun delete() = images.remove(auth.id(), ImageTarget.PROFILE_PICTURE, auth.id())
}
