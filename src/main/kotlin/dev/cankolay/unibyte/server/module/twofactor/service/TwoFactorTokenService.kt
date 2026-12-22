package dev.cankolay.unibyte.server.module.twofactor.service

import dev.cankolay.unibyte.server.common.model.JWTPayload
import dev.cankolay.unibyte.server.common.model.JwtPurpose
import dev.cankolay.unibyte.server.common.service.JwtService
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.twofactor.exception.InvalidTwoFactorTokenException
import org.springframework.stereotype.Service

@Service
class TwoFactorTokenService(
    private val jwtService: JwtService,
    private val authService: AuthService
) {
    fun pending(authorization: String?): JWTPayload {
        val jwt = jwtService.extract(jwt = authorization) ?: throw InvalidTwoFactorTokenException()
        val payload = jwtService.parse(jwt = jwt) ?: throw InvalidTwoFactorTokenException()

        return validatePending(payload = payload)
    }

    fun userId(authorization: String?): String {
        val jwt = jwtService.extract(jwt = authorization) ?: throw InvalidTwoFactorTokenException()
        val payload = jwtService.parse(jwt = jwt) ?: throw InvalidTwoFactorTokenException()

        return when (payload.purpose) {
            JwtPurpose.ACCESS -> authService.authenticate(jwt = jwt)?.user
                ?: throw InvalidTwoFactorTokenException()

            JwtPurpose.TWO_FACTOR_PENDING -> validatePending(payload = payload).user

            JwtPurpose.SECURITY -> throw InvalidTwoFactorTokenException()
        }
    }

    private fun validatePending(payload: JWTPayload): JWTPayload {
        if (payload.purpose != JwtPurpose.TWO_FACTOR_PENDING ||
            payload.user.isBlank() ||
            payload.id.isNullOrBlank() ||
            payload.type != null
        ) {
            throw InvalidTwoFactorTokenException()
        }

        return payload
    }
}
