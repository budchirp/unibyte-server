package dev.cankolay.unibyte.server.module.application.exception

import dev.cankolay.unibyte.server.common.exception.ApiException
import org.springframework.http.HttpStatus

class ApplicationNotFoundException :
    ApiException(status = HttpStatus.NOT_FOUND, code = "application_not_found", message = "Application not found")
