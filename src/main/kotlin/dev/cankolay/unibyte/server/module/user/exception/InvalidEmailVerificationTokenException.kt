package dev.cankolay.unibyte.server.module.user.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InvalidEmailVerificationTokenException :
    ApiException(
        status = HttpStatus.BAD_REQUEST,
        code = "invalid_email_verification_token"
    )
