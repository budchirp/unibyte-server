package dev.cankolay.unibyte.server.module.user.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class UserExistsException :
    ApiException(status = HttpStatus.CONFLICT, code = "user_exists", message = "User already exists")