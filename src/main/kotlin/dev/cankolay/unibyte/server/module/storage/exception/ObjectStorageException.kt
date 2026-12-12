package dev.cankolay.unibyte.server.module.storage.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

open class ObjectStorageException(
    cause: Throwable? = null
) : ApiException(
    status = HttpStatus.SERVICE_UNAVAILABLE,
    code = "storage_error",
    cause = cause
)
