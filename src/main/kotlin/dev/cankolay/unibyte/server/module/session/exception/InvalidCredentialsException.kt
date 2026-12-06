package dev.cankolay.unibyte.server.module.session.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InvalidCredentialsException :
    ApiException(status = HttpStatus.UNAUTHORIZED, code = "invalid_credentials", message = "Invalid credentials")
