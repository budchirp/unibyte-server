package dev.cankolay.unibyte.server.module.session.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.service.RequestInfoService
import dev.cankolay.unibyte.server.common.util.UserAgentParser
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.session.dto.SessionDto
import dev.cankolay.unibyte.server.module.session.dto.request.CreateSessionRequestDto
import dev.cankolay.unibyte.server.module.session.dto.response.CreateSessionResponseDto
import dev.cankolay.unibyte.server.module.session.mapper.toDto
import dev.cankolay.unibyte.server.module.session.service.SessionService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/session")
class SessionController(
    private val responses: ApiResponseFactory,
    private val sessionService: SessionService,
    private val requestInfoService: RequestInfoService,
    private val userAgentParser: UserAgentParser
) {
    @PostMapping
    fun create(
        request: HttpServletRequest,
        @Valid @RequestBody body: CreateSessionRequestDto
    ): ResponseEntity<ApiResponseDto<CreateSessionResponseDto>> {
        val userAgent = requestInfoService.getUserAgent(request = request)
        val ip = requestInfoService.getClientIp(request = request)

        return responses.ok(
            data = CreateSessionResponseDto(
                token = sessionService.create(
                    userAgent = userAgentParser(userAgent = userAgent),
                    ip = ip,
                    email = body.email,
                    password = body.password
                )
            )
        )
    }

    @GetMapping("/all")
    fun getAll(): ResponseEntity<ApiResponseDto<List<SessionDto>>> =
        responses.ok(data = sessionService.getAll().map { it.toDto() })

    @GetMapping("/{token}")
    fun get(@PathVariable token: String): ResponseEntity<ApiResponseDto<SessionDto>> =
        responses.ok(data = sessionService.get(tokenId = token).toDto())

    @GetMapping
    fun get(): ResponseEntity<ApiResponseDto<SessionDto>> =
        responses.ok(data = sessionService.get().toDto())

    @DeleteMapping
    fun delete(): ResponseEntity<ApiResponseDto<Nothing>> {
        sessionService.delete()
        return responses.ok()
    }

    @DeleteMapping("/{token}")
    fun delete(@PathVariable token: String): ResponseEntity<ApiResponseDto<Nothing>> {
        sessionService.delete(tokenId = token)
        return responses.ok()
    }
}
