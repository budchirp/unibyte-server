package dev.cankolay.unibyte.server.module.security.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.security.dto.request.CreateSecurityTokenRequestDto
import dev.cankolay.unibyte.server.module.security.dto.request.VerifySecurityTokenRequestDto
import dev.cankolay.unibyte.server.module.security.dto.response.CreateSecurityTokenResponseDto
import dev.cankolay.unibyte.server.module.security.service.SecurityTokenService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth/security/token")
class SecurityTokenController(
    private val responses: ApiResponseFactory,
    private val securityTokenService: SecurityTokenService,
) {
    @PostMapping
    fun create(@Valid @RequestBody body: CreateSecurityTokenRequestDto): ResponseEntity<ApiResponseDto<CreateSecurityTokenResponseDto>> =
        responses.ok(
            data = CreateSecurityTokenResponseDto(
                token = securityTokenService.create(password = body.password)
            )
        )

    @PostMapping("/verify")
    fun verify(@Valid @RequestBody body: VerifySecurityTokenRequestDto): ResponseEntity<ApiResponseDto<Nothing>> {
        securityTokenService.verify(jwt = body.token)

        return responses.ok()
    }
}
