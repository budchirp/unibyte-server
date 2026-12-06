package dev.cankolay.unibyte.server.module.auth.security

import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import org.springframework.web.servlet.LocaleResolver
import tools.jackson.databind.ObjectMapper
import java.nio.charset.StandardCharsets

@Component
class ApiAuthenticationEntryPoint(
    private val responses: ApiResponseFactory,
    private val objectMapper: ObjectMapper,
    private val localeResolver: LocaleResolver
) : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = StandardCharsets.UTF_8.name()
        objectMapper.writeValue(
            response.writer,
            responses.error(code = "unauthorized", locale = localeResolver.resolveLocale(request))
        )
    }
}
