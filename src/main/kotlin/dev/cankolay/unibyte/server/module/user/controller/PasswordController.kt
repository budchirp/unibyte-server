package dev.cankolay.unibyte.server.module.user.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.service.RequestInfoService
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.user.dto.request.ConfirmPasswordResetRequestDto
import dev.cankolay.unibyte.server.module.user.dto.request.PasswordResetRequestDto
import dev.cankolay.unibyte.server.module.user.dto.request.UpdatePasswordRequestDto
import dev.cankolay.unibyte.server.module.user.service.PasswordResetService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user/password")
class PasswordController(
    private val responses: ApiResponseFactory,
    private val passwordResetService: PasswordResetService,
    private val requestInfoService: RequestInfoService
) {
    @PostMapping
    fun updatePassword(
        @Valid @RequestBody body: UpdatePasswordRequestDto
    ): ResponseEntity<ApiResponseDto<Nothing>> {
        passwordResetService.updatePassword(
            securityToken = body.token,
            password = body.password
        )

        return responses.ok()
    }

    @PostMapping("/reset")
    fun requestReset(
        request: HttpServletRequest,
        @Valid @RequestBody body: PasswordResetRequestDto
    ): ResponseEntity<ApiResponseDto<Nothing>> {
        passwordResetService.requestReset(
            email = body.email,
            ip = requestInfoService.getClientIp(request = request)
        )

        return responses.accepted()
    }

    @PostMapping("/reset/confirm")
    fun confirmReset(
        request: HttpServletRequest,
        @Valid @RequestBody body: ConfirmPasswordResetRequestDto
    ): ResponseEntity<ApiResponseDto<Nothing>> {
        passwordResetService.confirmReset(
            tokenId = body.token,
            password = body.password,
            ip = requestInfoService.getClientIp(request = request)
        )

        return responses.ok()
    }
}
