package dev.cankolay.unibyte.server.module.auth.twofactor.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class TwoFactorMethodExistsException :
    ApiException(status = HttpStatus.CONFLICT, code = "two_factor_method_exists")
