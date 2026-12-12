package dev.cankolay.unibyte.server.module.user.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InvalidPasswordResetTokenException :
    ApiException(
        status = HttpStatus.BAD_REQUEST,
        code = "invalid_password_reset_token"
    )
