package dev.cankolay.unibyte.server.module.auth.twofactor.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class TwoFactorMethodNotFoundException :
    ApiException(status = HttpStatus.NOT_FOUND, code = "two_factor_method_not_found")
