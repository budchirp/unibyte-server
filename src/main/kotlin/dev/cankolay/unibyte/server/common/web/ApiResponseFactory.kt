package dev.cankolay.unibyte.server.common.web

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.service.I18nService
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import java.util.*

@Component
class ApiResponseFactory(private val i18nService: I18nService) {
    fun <T> ok(data: T): ResponseEntity<ApiResponseDto<T>> =
        ResponseEntity.ok(success(data = data))

    fun ok(): ResponseEntity<ApiResponseDto<Nothing>> =
        ResponseEntity.ok(success())

    fun <T> created(data: T): ResponseEntity<ApiResponseDto<T>> =
        ResponseEntity.status(HttpStatus.CREATED).body(success(data = data))

    fun accepted(): ResponseEntity<ApiResponseDto<Nothing>> =
        ResponseEntity.status(HttpStatus.ACCEPTED).body(success())

    fun <T> success(data: T): ApiResponseDto<T> = ApiResponseDto(
        code = SUCCESS,
        message = i18nService.get(key = SUCCESS),
        data = data
    )

    fun success(): ApiResponseDto<Nothing> = ApiResponseDto(
        code = SUCCESS,
        message = i18nService.get(key = SUCCESS)
    )

    fun error(code: String, locale: Locale = LocaleContextHolder.getLocale()): ApiResponseDto<Nothing> = ApiResponseDto(
        error = true,
        code = code,
        message = i18nService.getNullable(key = code, locale = locale) ?: code
    )

    companion object {
        const val SUCCESS = "success"
    }
}
