package dev.cankolay.unibyte.server.module.auth.security

import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import org.springframework.web.servlet.LocaleResolver
import tools.jackson.databind.ObjectMapper
import java.nio.charset.StandardCharsets

@Component
class ApiAccessDeniedHandler(
    private val responses: ApiResponseFactory,
    private val objectMapper: ObjectMapper,
    private val localeResolver: LocaleResolver
) : AccessDeniedHandler {
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        response.status = HttpServletResponse.SC_FORBIDDEN
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = StandardCharsets.UTF_8.name()
        objectMapper.writeValue(
            response.writer,
            responses.error(code = "insufficient_permissions", locale = localeResolver.resolveLocale(request))
        )
    }
}
