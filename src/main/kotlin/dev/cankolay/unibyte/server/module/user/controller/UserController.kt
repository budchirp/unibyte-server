package dev.cankolay.unibyte.server.module.user.controller

import dev.cankolay.unibyte.server.common.model.ApiResponse
import dev.cankolay.unibyte.server.common.service.RequestInfoService
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.user.dto.UserDto
import dev.cankolay.unibyte.server.module.user.dto.UserProfileDto
import dev.cankolay.unibyte.server.module.user.dto.request.CreateUserRequestDto
import dev.cankolay.unibyte.server.module.user.dto.request.DeleteUserRequestDto
import dev.cankolay.unibyte.server.module.user.mapper.toDto
import dev.cankolay.unibyte.server.module.user.mapper.toProfileDto
import dev.cankolay.unibyte.server.module.user.service.UserService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/user")
class UserController(
    private val responses: ApiResponseFactory,
    private val storage: ObjectStorage,
    private val userService: UserService,
    private val requestInfoService: RequestInfoService
) {
    @PostMapping
    fun create(
        request: HttpServletRequest,
        @Valid @RequestBody body: CreateUserRequestDto
    ): ResponseEntity<ApiResponse<UserDto>> =
        responses.created(
            data = userService.create(
                email = body.email,
                username = body.username,
                password = body.password,
                ip = requestInfoService.getClientIp(request = request)
            ).toDto(storage)
        )

    @GetMapping
    fun get(): ResponseEntity<ApiResponse<UserDto>> =
        responses.ok(data = userService.get().toDto(storage))

    @GetMapping("/{username}")
    fun getByUsername(@PathVariable username: String): ResponseEntity<ApiResponse<UserProfileDto>> =
        responses.ok(data = userService.getByUsername(username = username).toProfileDto(storage))

    @DeleteMapping
    fun delete(@Valid @RequestBody body: DeleteUserRequestDto): ResponseEntity<ApiResponse<Nothing>> {
        userService.delete(securityToken = body.token)
        return responses.ok()
    }
}
