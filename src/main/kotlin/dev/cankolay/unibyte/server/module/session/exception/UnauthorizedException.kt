package dev.cankolay.unibyte.server.module.session.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class UnauthorizedException :
    ApiException(status = HttpStatus.UNAUTHORIZED, code = "unauthorized", message = "Unauthorized access")