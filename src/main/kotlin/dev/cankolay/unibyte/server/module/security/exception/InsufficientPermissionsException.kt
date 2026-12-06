package dev.cankolay.unibyte.server.module.security.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InsufficientPermissionsException :
    ApiException(status = HttpStatus.FORBIDDEN, code = "insufficient_permissions", message = "Insufficient permissions")
