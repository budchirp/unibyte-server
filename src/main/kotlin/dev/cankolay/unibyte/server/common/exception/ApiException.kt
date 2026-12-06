package dev.cankolay.unibyte.server.common.exception

import org.springframework.http.HttpStatus

open class ApiException(
    val status: HttpStatus = HttpStatus.BAD_REQUEST,
    val code: String,
    override val message: String,
    cause: Throwable? = null
) :
    RuntimeException(message, cause)