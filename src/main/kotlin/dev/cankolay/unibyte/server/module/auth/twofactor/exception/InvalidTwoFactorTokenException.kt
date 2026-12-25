package dev.cankolay.unibyte.server.module.auth.twofactor.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InvalidTwoFactorTokenException :
    ApiException(status = HttpStatus.UNAUTHORIZED, code = "invalid_two_factor_token")
