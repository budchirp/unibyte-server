package dev.cankolay.unibyte.server.module.auth.twofactor.service

import dev.cankolay.unibyte.server.common.properties.ApplicationProperties
import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorMethod
import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorMethodType
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.InvalidTwoFactorCodeException
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.TwoFactorMethodExistsException
import dev.cankolay.unibyte.server.module.auth.twofactor.exception.TwoFactorMethodNotFoundException
import dev.cankolay.unibyte.server.module.auth.twofactor.model.TotpEnrollmentResult
import dev.cankolay.unibyte.server.module.auth.twofactor.repository.TwoFactorMethodRepository
import dev.cankolay.unibyte.server.module.security.service.SecurityTokenService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class TwoFactorService(
    private val methodRepository: TwoFactorMethodRepository,
    private val auth: AuthService,
    private val securityTokenService: SecurityTokenService,
    private val totpService: TotpService,
    private val rateLimiter: RateLimiter,
    private val application: ApplicationProperties
) {
    @Transactional(readOnly = true)
    fun getAll(userId: String): List<TwoFactorMethod> =
        methodRepository.findAllByUserIdAndConfirmedAtIsNotNull(userId = userId)

    @Transactional
    fun setupTotp(securityToken: String): TotpEnrollmentResult {
        auth.validateSession()
        val user = auth.user()
        securityTokenService.consume(jwt = securityToken)

        if (methodRepository.findByUserIdAndTypeAndConfirmedAtIsNotNull(
                userId = user.id,
                type = TwoFactorMethodType.TOTP
            ) != null
        ) {
            throw TwoFactorMethodExistsException()
        }

        methodRepository.findByUserIdAndTypeAndConfirmedAtIsNull(
            userId = user.id,
            type = TwoFactorMethodType.TOTP
        )?.let { existing ->
            methodRepository.delete(existing)
            methodRepository.flush()
        }

        val secret = totpService.generateSecret()
        val method = methodRepository.save(
            TwoFactorMethod(
                user = user,
                type = TwoFactorMethodType.TOTP,
                secret = secret
            )
        )

        return TotpEnrollmentResult(
            methodId = method.id,
            secret = secret,
            otpauthUri = totpService.provisioningUri(
                issuer = application.name,
                account = user.username,
                secret = secret
            )
        )
    }

    @Transactional
    fun confirmTotp(methodId: String, code: String): TwoFactorMethod {
        auth.validateSession()
        val user = auth.user()

        rateLimiter.enforce(
            policy = RateLimitPolicy.TWO_FACTOR_CONFIRM_USER,
            key = "two-factor:confirm:user:${user.id}"
        )

        val method = methodRepository.findByIdAndUserIdAndTypeAndConfirmedAtIsNull(
            id = methodId,
            userId = user.id,
            type = TwoFactorMethodType.TOTP
        ) ?: throw TwoFactorMethodNotFoundException()

        val secret = method.secret ?: throw InvalidTwoFactorCodeException()
        if (!totpService.verify(secret = secret, code = code)) {
            throw InvalidTwoFactorCodeException()
        }

        method.confirmedAt = Instant.now()
        return methodRepository.save(method)
    }

    @Transactional
    fun enableEmail(securityToken: String): TwoFactorMethod {
        auth.validateSession()
        val user = auth.user()
        securityTokenService.consume(jwt = securityToken)

        if (methodRepository.findByUserIdAndTypeAndConfirmedAtIsNotNull(
                userId = user.id,
                type = TwoFactorMethodType.EMAIL
            ) != null
        ) {
            throw TwoFactorMethodExistsException()
        }

        return methodRepository.save(
            TwoFactorMethod(
                user = user,
                type = TwoFactorMethodType.EMAIL,
                confirmedAt = Instant.now()
            )
        )
    }

    @Transactional
    fun delete(methodId: String, securityToken: String) {
        auth.validateSession()
        val user = auth.user()
        securityTokenService.consume(jwt = securityToken)

        val method = methodRepository.findByIdAndUserId(id = methodId, userId = user.id)
            ?: throw TwoFactorMethodNotFoundException()

        methodRepository.delete(method)
    }
}
