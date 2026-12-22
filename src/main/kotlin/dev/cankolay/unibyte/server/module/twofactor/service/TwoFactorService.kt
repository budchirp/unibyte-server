package dev.cankolay.unibyte.server.module.twofactor.service

import dev.cankolay.unibyte.server.common.properties.AppProperties
import dev.cankolay.unibyte.server.common.util.Encryptor
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.security.service.SecurityTokenService
import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethod
import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethodType
import dev.cankolay.unibyte.server.module.twofactor.exception.InvalidTwoFactorCodeException
import dev.cankolay.unibyte.server.module.twofactor.exception.TwoFactorMethodExistsException
import dev.cankolay.unibyte.server.module.twofactor.exception.TwoFactorMethodNotFoundException
import dev.cankolay.unibyte.server.module.twofactor.model.TotpEnrollmentResult
import dev.cankolay.unibyte.server.module.twofactor.repository.TwoFactorMethodRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class TwoFactorService(
    private val repository: TwoFactorMethodRepository,
    private val auth: AuthService,
    private val securityTokenService: SecurityTokenService,
    private val totpService: TotpService,
    private val encryptor: Encryptor,
    private val app: AppProperties
) {
    @Transactional(readOnly = true)
    fun getAll(userId: String): List<TwoFactorMethod> =
        repository.findAllByUserIdAndConfirmedAtIsNotNull(userId = userId)

    @Transactional
    fun setupTotp(securityToken: String): TotpEnrollmentResult {
        auth.validateSession()
        val user = auth.user()
        securityTokenService.consume(jwt = securityToken)

        if (repository.findByUserIdAndTypeAndConfirmedAtIsNotNull(
                userId = user.id,
                type = TwoFactorMethodType.TOTP
            ) != null
        ) {
            throw TwoFactorMethodExistsException()
        }

        repository.findByUserIdAndTypeAndConfirmedAtIsNull(
            userId = user.id,
            type = TwoFactorMethodType.TOTP
        )?.let { existing ->
            repository.delete(existing)
            repository.flush()
        }

        val secret = totpService.generateSecret()
        val method = repository.save(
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
                issuer = app.name,
                account = user.username,
                secret = secret
            )
        )
    }

    @Transactional
    fun confirmTotp(methodId: String, code: String): TwoFactorMethod {
        auth.validateSession()
        val user = auth.user()

        val method = repository.findByIdAndUserIdAndTypeAndConfirmedAtIsNull(
            id = methodId,
            userId = user.id,
            type = TwoFactorMethodType.TOTP
        ) ?: throw TwoFactorMethodNotFoundException()

        val secret = method.secret ?: throw InvalidTwoFactorCodeException()
        if (!totpService.verify(secret = secret, code = code)) {
            throw InvalidTwoFactorCodeException()
        }

        method.confirmedAt = Instant.now()
        return repository.save(method)
    }

    @Transactional
    fun enableEmail(securityToken: String): TwoFactorMethod {
        auth.validateSession()
        val user = auth.user()
        securityTokenService.consume(jwt = securityToken)

        if (repository.findByUserIdAndTypeAndConfirmedAtIsNotNull(
                userId = user.id,
                type = TwoFactorMethodType.EMAIL
            ) != null
        ) {
            throw TwoFactorMethodExistsException()
        }

        return repository.save(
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

        val method = repository.findByIdAndUserId(id = methodId, userId = user.id)
            ?: throw TwoFactorMethodNotFoundException()

        repository.delete(method)
    }
}
