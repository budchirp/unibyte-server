package dev.cankolay.unibyte.server.module.storage.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

open class ObjectStorageException(
    message: String = "Storage operation failed",
    cause: Throwable? = null
) : ApiException(
    status = HttpStatus.SERVICE_UNAVAILABLE,
    code = "storage_error",
    message = message,
    cause = cause
)
