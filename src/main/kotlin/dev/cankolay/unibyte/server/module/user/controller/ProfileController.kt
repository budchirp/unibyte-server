package dev.cankolay.unibyte.server.module.user.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.image.dto.CreateImageUploadRequestDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageUploadDto
import dev.cankolay.unibyte.server.module.user.dto.ProfileDto
import dev.cankolay.unibyte.server.module.user.dto.request.ProfileRequestDto
import dev.cankolay.unibyte.server.module.user.mapper.toDto
import dev.cankolay.unibyte.server.module.user.service.ProfilePictureService
import dev.cankolay.unibyte.server.module.user.service.ProfileService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/user/profile")
class ProfileController(
    private val responses: ApiResponseFactory,
    private val storage: ObjectStorage,
    private val profileService: ProfileService,
    private val profilePictureService: ProfilePictureService
) {
    @PatchMapping
    fun update(@Valid @RequestBody body: ProfileRequestDto): ResponseEntity<ApiResponseDto<ProfileDto>> {
        val profile = profileService.update(
            name = body.name,
            gender = body.gender,
            `public` = body.`public`,
            dev = body.dev
        )

        return responses.ok(data = profile.toDto(storage = storage))
    }

    @PostMapping("/picture/uploads")
    fun initiate(@Valid @RequestBody body: CreateImageUploadRequestDto): ResponseEntity<ApiResponseDto<ImageUploadDto>> =
        responses.created(
            data = profilePictureService.initiate(
                contentType = body.contentType,
                contentLength = body.contentLength
            )
        )

    @PostMapping("/picture/uploads/{uploadId}/complete")
    fun complete(@PathVariable uploadId: String): ResponseEntity<ApiResponseDto<ImageDto>> =
        responses.ok(data = profilePictureService.complete(uploadId = uploadId))

    @DeleteMapping("/picture")
    fun delete(): ResponseEntity<ApiResponseDto<Nothing>> {
        profilePictureService.delete()
        return responses.ok()
    }
}
