package dev.cankolay.unibyte.server.common.properties

import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimitRule
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import java.time.Duration

@Component
@ConfigurationProperties(prefix = "app.rate-limit")
data class RateLimitProperties(
    var registration: Registration = Registration(),
    var login: Login = Login(),
    var emailVerification: EmailVerification = EmailVerification(),
    var passwordReset: PasswordReset = PasswordReset(),
    var securityToken: SecurityToken = SecurityToken(),
    var twoFactor: TwoFactor = TwoFactor(),
    var image: Image = Image(),
    var emailDelivery: EmailDelivery = EmailDelivery()
) {
    fun rule(policy: RateLimitPolicy): RateLimitRule = when (policy) {
        RateLimitPolicy.REGISTRATION_ADDRESS -> registration.address
        RateLimitPolicy.REGISTRATION_EMAIL -> registration.email
        RateLimitPolicy.LOGIN_ADDRESS -> login.address
        RateLimitPolicy.LOGIN_EMAIL -> login.email
        RateLimitPolicy.EMAIL_VERIFICATION_RESEND_ADDRESS -> emailVerification.resendAddress
        RateLimitPolicy.EMAIL_VERIFICATION_RESEND_USER -> emailVerification.resendUser
        RateLimitPolicy.EMAIL_VERIFICATION_ADDRESS -> emailVerification.verifyAddress
        RateLimitPolicy.PASSWORD_RESET_REQUEST_ADDRESS -> passwordReset.requestAddress
        RateLimitPolicy.PASSWORD_RESET_REQUEST_EMAIL -> passwordReset.requestEmail
        RateLimitPolicy.PASSWORD_RESET_CONFIRM_ADDRESS -> passwordReset.confirmAddress
        RateLimitPolicy.SECURITY_TOKEN_CREATE_USER -> securityToken.createUser
        RateLimitPolicy.SECURITY_TOKEN_VERIFY_USER -> securityToken.verifyUser
        RateLimitPolicy.SECURITY_TOKEN_CONSUME_USER -> securityToken.consumeUser
        RateLimitPolicy.TWO_FACTOR_CHALLENGE_ADDRESS -> twoFactor.challengeAddress
        RateLimitPolicy.TWO_FACTOR_CHALLENGE_PENDING -> twoFactor.challengePending
        RateLimitPolicy.TWO_FACTOR_VERIFY_ADDRESS -> twoFactor.verifyAddress
        RateLimitPolicy.TWO_FACTOR_VERIFY_PENDING -> twoFactor.verifyPending
        RateLimitPolicy.TWO_FACTOR_CONFIRM_USER -> twoFactor.confirmUser
        RateLimitPolicy.IMAGE_INITIATE_GLOBAL -> image.initiateGlobal
        RateLimitPolicy.IMAGE_INITIATE_USER -> image.initiateUser
        RateLimitPolicy.IMAGE_COMPLETE_GLOBAL -> image.completeGlobal
        RateLimitPolicy.IMAGE_COMPLETE_USER -> image.completeUser
        RateLimitPolicy.EMAIL_GLOBAL_HOURLY -> emailDelivery.hourly
        RateLimitPolicy.EMAIL_GLOBAL_DAILY -> emailDelivery.daily
        RateLimitPolicy.EMAIL_RECIPIENT -> emailDelivery.recipient
    }

    data class Registration(
        var address: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofHours(1)),
        var email: RateLimitRule = RateLimitRule(limit = 3, window = Duration.ofDays(1))
    )

    data class Login(
        var address: RateLimitRule = RateLimitRule(limit = 30, window = Duration.ofMinutes(15)),
        var email: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofMinutes(15))
    )

    data class EmailVerification(
        var resendAddress: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofHours(1)),
        var resendUser: RateLimitRule = RateLimitRule(limit = 2, window = Duration.ofHours(1)),
        var verifyAddress: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofMinutes(15))
    )

    data class PasswordReset(
        var requestAddress: RateLimitRule = RateLimitRule(limit = 3, window = Duration.ofHours(1)),
        var requestEmail: RateLimitRule = RateLimitRule(limit = 2, window = Duration.ofHours(1)),
        var confirmAddress: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofHours(1))
    )

    data class SecurityToken(
        var createUser: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofMinutes(15)),
        var verifyUser: RateLimitRule = RateLimitRule(limit = 20, window = Duration.ofMinutes(15)),
        var consumeUser: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofMinutes(15))
    )

    data class TwoFactor(
        var challengeAddress: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofHours(1)),
        var challengePending: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofMinutes(10)),
        var verifyAddress: RateLimitRule = RateLimitRule(limit = 30, window = Duration.ofMinutes(15)),
        var verifyPending: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofMinutes(15)),
        var confirmUser: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofMinutes(15))
    )

    data class Image(
        var initiateGlobal: RateLimitRule = RateLimitRule(limit = 100, window = Duration.ofHours(1)),
        var initiateUser: RateLimitRule = RateLimitRule(limit = 10, window = Duration.ofHours(1)),
        var completeGlobal: RateLimitRule = RateLimitRule(limit = 200, window = Duration.ofHours(1)),
        var completeUser: RateLimitRule = RateLimitRule(limit = 20, window = Duration.ofHours(1))
    )

    data class EmailDelivery(
        var hourly: RateLimitRule = RateLimitRule(limit = 100, window = Duration.ofHours(1)),
        var daily: RateLimitRule = RateLimitRule(limit = 500, window = Duration.ofDays(1)),
        var recipient: RateLimitRule = RateLimitRule(limit = 5, window = Duration.ofHours(1))
    )
}
