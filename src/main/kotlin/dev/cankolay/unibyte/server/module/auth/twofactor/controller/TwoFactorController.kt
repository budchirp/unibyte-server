package dev.cankolay.unibyte.server.module.auth.twofactor.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.service.RequestInfoService
import dev.cankolay.unibyte.server.common.util.UserAgentParser
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.request.ConfirmTotpRequestDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.request.ManageTwoFactorRequestDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.request.TwoFactorChallengeRequestDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.request.TwoFactorVerificationRequestDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.response.TotpSetupResponseDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.response.TwoFactorChallengeResponseDto
import dev.cankolay.unibyte.server.module.auth.twofactor.dto.response.TwoFactorMethodDto
import dev.cankolay.unibyte.server.module.auth.twofactor.mapper.toDto
import dev.cankolay.unibyte.server.module.auth.twofactor.service.TwoFactorLoginService
import dev.cankolay.unibyte.server.module.auth.twofactor.service.TwoFactorService
import dev.cankolay.unibyte.server.module.auth.twofactor.service.TwoFactorTokenService
import dev.cankolay.unibyte.server.module.session.dto.response.CreateSessionResponseDto
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth/2fa")
class TwoFactorController(
    private val responses: ApiResponseFactory,
    private val tokenService: TwoFactorTokenService,
    private val twoFactorService: TwoFactorService,
    private val twoFactorLoginService: TwoFactorLoginService,
    private val requestInfoService: RequestInfoService,
    private val userAgentParser: UserAgentParser
) {
    @GetMapping
    fun getAll(
        @RequestHeader(name = "Authorization", required = false) authorization: String?
    ): ResponseEntity<ApiResponseDto<List<TwoFactorMethodDto>>> {
        val userId = tokenService.userId(authorization = authorization)
        return responses.ok(
            data = twoFactorService.getAll(userId = userId).map { it.toDto() }
        )
    }

    @PostMapping("/challenge")
    fun challenge(
        request: HttpServletRequest,
        @RequestHeader(name = "Authorization", required = false) authorization: String?,
        @Valid @RequestBody body: TwoFactorChallengeRequestDto
    ): ResponseEntity<ApiResponseDto<TwoFactorChallengeResponseDto>> {
        val result = twoFactorLoginService.issueChallenge(
            authorization = authorization,
            methodId = body.methodId,
            ip = requestInfoService.getClientIp(request = request)
        )

        return responses.ok(
            data = TwoFactorChallengeResponseDto(
                challengeId = result.challengeId,
                type = result.type,
                expiresAt = result.expiresAt
            )
        )
    }

    @PostMapping("/verify")
    fun verify(
        request: HttpServletRequest,
        @RequestHeader(name = "Authorization", required = false) authorization: String?,
        @Valid @RequestBody body: TwoFactorVerificationRequestDto
    ): ResponseEntity<ApiResponseDto<CreateSessionResponseDto>> {
        val userAgent = requestInfoService.getUserAgent(request = request)
        val token = twoFactorLoginService.verify(
            authorization = authorization,
            challengeId = body.challengeId,
            code = body.code,
            ip = requestInfoService.getClientIp(request = request),
            userAgent = userAgentParser(userAgent = userAgent)
        )

        return responses.ok(
            data = CreateSessionResponseDto(token = token)
        )
    }

    @PostMapping("/totp")
    fun setupTotp(
        @Valid @RequestBody body: ManageTwoFactorRequestDto
    ): ResponseEntity<ApiResponseDto<TotpSetupResponseDto>> {
        val result = twoFactorService.setupTotp(securityToken = body.token)
        return responses.ok(
            data = TotpSetupResponseDto(
                methodId = result.methodId,
                secret = result.secret,
                otpauthUri = result.otpauthUri
            )
        )
    }

    @PostMapping("/totp/verify")
    fun confirmTotp(
        @Valid @RequestBody body: ConfirmTotpRequestDto
    ): ResponseEntity<ApiResponseDto<TwoFactorMethodDto>> =
        responses.ok(
            data = twoFactorService.confirmTotp(
                methodId = body.methodId,
                code = body.code
            ).toDto()
        )

    @PostMapping("/email")
    fun enableEmail(
        @Valid @RequestBody body: ManageTwoFactorRequestDto
    ): ResponseEntity<ApiResponseDto<TwoFactorMethodDto>> =
        responses.ok(
            data = twoFactorService.enableEmail(securityToken = body.token).toDto()
        )

    @DeleteMapping("/{methodId}")
    fun delete(
        @PathVariable methodId: String,
        @Valid @RequestBody body: ManageTwoFactorRequestDto
    ): ResponseEntity<ApiResponseDto<Nothing>> {
        twoFactorService.delete(methodId = methodId, securityToken = body.token)
        return responses.ok()
    }
}
