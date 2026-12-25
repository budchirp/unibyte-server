package dev.cankolay.unibyte.server.module.user.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.properties.ApplicationProperties
import dev.cankolay.unibyte.server.common.service.RequestInfoService
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.user.dto.request.VerifyEmailRequestDto
import dev.cankolay.unibyte.server.module.user.service.EmailVerificationService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.util.UriComponentsBuilder

@RestController
@RequestMapping("/user/email")
class EmailVerificationController(
    private val responses: ApiResponseFactory,
    private val emailVerificationService: EmailVerificationService,
    private val requestInfoService: RequestInfoService,
    private val application: ApplicationProperties
) {
    @PostMapping("/verify")
    fun verify(
        request: HttpServletRequest,
        @Valid @RequestBody body: VerifyEmailRequestDto
    ): ResponseEntity<ApiResponseDto<Nothing>> {
        emailVerificationService.verify(
            tokenId = body.token,
            ip = requestInfoService.getClientIp(request = request)
        )

        return responses.ok()
    }

    @GetMapping("/verify")
    fun verifyLink(
        request: HttpServletRequest,
        @RequestParam token: String
    ): ResponseEntity<Void> {
        val verified = try {
            emailVerificationService.verify(
                tokenId = token,
                ip = requestInfoService.getClientIp(request = request)
            )
            true
        } catch (exception: RateLimitedException) {
            throw exception
        } catch (_: ApiException) {
            false
        }

        val location = UriComponentsBuilder.fromUriString(application.url)
            .queryParam("verified", verified)
            .build()
            .toUri()

        return ResponseEntity.status(HttpStatus.FOUND).location(location).build()
    }

    @PostMapping("/resend")
    fun resend(request: HttpServletRequest): ResponseEntity<ApiResponseDto<Nothing>> {
        emailVerificationService.resend(
            ip = requestInfoService.getClientIp(request = request)
        )

        return responses.accepted()
    }
}
