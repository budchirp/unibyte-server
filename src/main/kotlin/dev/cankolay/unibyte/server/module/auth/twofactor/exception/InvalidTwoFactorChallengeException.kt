package dev.cankolay.unibyte.server.module.auth.twofactor.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class InvalidTwoFactorChallengeException :
    ApiException(status = HttpStatus.BAD_REQUEST, code = "invalid_two_factor_challenge")
