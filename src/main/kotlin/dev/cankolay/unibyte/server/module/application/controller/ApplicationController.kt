package dev.cankolay.unibyte.server.module.application.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.application.dto.ApplicationDto
import dev.cankolay.unibyte.server.module.application.dto.request.CreateApplicationRequestDto
import dev.cankolay.unibyte.server.module.application.dto.request.UpdateApplicationRequestDto
import dev.cankolay.unibyte.server.module.application.mapper.toDto
import dev.cankolay.unibyte.server.module.application.service.ApplicationIconService
import dev.cankolay.unibyte.server.module.application.service.ApplicationService
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.image.dto.CreateImageUploadRequestDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageDto
import dev.cankolay.unibyte.server.module.storage.image.dto.ImageUploadDto
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/application")
class ApplicationController(
    private val responses: ApiResponseFactory,
    private val storage: ObjectStorage,
    private val applicationService: ApplicationService,
    private val applicationIconService: ApplicationIconService
) {
    @PostMapping
    fun create(@Valid @RequestBody body: CreateApplicationRequestDto): ResponseEntity<ApiResponseDto<ApplicationDto>> =
        responses.created(
            data = applicationService.create(
                name = body.name,
                description = body.description
            ).toDto(storage = storage)
        )

    @PatchMapping("/{id}")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody body: UpdateApplicationRequestDto
    ): ResponseEntity<ApiResponseDto<ApplicationDto>> =
        responses.ok(
            data = applicationService.update(
                id = id,
                name = body.name,
                description = body.description
            ).toDto(storage = storage)
        )

    @PostMapping("/{id}/icon/uploads")
    fun initiateIcon(
        @PathVariable id: String,
        @Valid @RequestBody body: CreateImageUploadRequestDto
    ): ResponseEntity<ApiResponseDto<ImageUploadDto>> =
        responses.created(
            data = applicationIconService.initiate(
                applicationId = id,
                contentType = body.contentType,
                contentLength = body.contentLength
            )
        )

    @PostMapping("/{id}/icon/uploads/{uploadId}/complete")
    fun completeIcon(
        @PathVariable id: String,
        @PathVariable uploadId: String
    ): ResponseEntity<ApiResponseDto<ImageDto>> =
        responses.ok(
            data = applicationIconService.complete(
                applicationId = id,
                uploadId = uploadId
            )
        )

    @DeleteMapping("/{id}/icon")
    fun deleteIcon(@PathVariable id: String): ResponseEntity<ApiResponseDto<Nothing>> {
        applicationIconService.delete(applicationId = id)

        return responses.ok()
    }

    @GetMapping("/all")
    fun getAll(): ResponseEntity<ApiResponseDto<List<ApplicationDto>>> =
        responses.ok(data = applicationService.getAll().map { it.toDto(storage = storage) })

    @GetMapping("/{id}")
    fun get(@PathVariable id: String): ResponseEntity<ApiResponseDto<ApplicationDto>> =
        responses.ok(data = applicationService.get(id = id).toDto(storage = storage))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: String): ResponseEntity<ApiResponseDto<Nothing>> {
        applicationService.delete(id = id)

        return responses.ok()
    }
}
