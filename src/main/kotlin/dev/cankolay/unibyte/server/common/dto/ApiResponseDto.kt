package dev.cankolay.unibyte.server.common.dto

data class ApiResponseDto<T>(
    val error: Boolean = false,
    val code: String,
    val message: String = code,
    val data: T? = null
)
