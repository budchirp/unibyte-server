package dev.cankolay.unibyte.server.module.email.service

import dev.cankolay.unibyte.server.common.properties.AppProperties
import dev.cankolay.unibyte.server.common.properties.aws.AwsProperties
import dev.cankolay.unibyte.server.common.service.I18nService
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.email.model.EmailMessage
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder
import java.time.Duration

@Component
class EmailContentFactory(
    private val app: AppProperties,
    private val aws: AwsProperties,
    private val i18n: I18nService
) {
    fun verification(to: String, username: String, token: String): EmailMessage =
        compose(
            to = to,
            username = username,
            token = token,
            url = aws.ses.verificationUrl,
            subjectKey = "email_verification_subject",
            bodyKey = "email_verification_body",
            duration = Ttl.EMAIL_VERIFICATION
        )

    fun passwordReset(to: String, username: String, token: String): EmailMessage =
        compose(
            to = to,
            username = username,
            token = token,
            url = aws.ses.passwordResetUrl,
            subjectKey = "email_password_reset_subject",
            bodyKey = "email_password_reset_body",
            duration = Ttl.PASSWORD_RESET
        )

    fun twoFactorCode(to: String, username: String, code: String, duration: Duration): EmailMessage =
        EmailMessage(
            to = to,
            subject = i18n.get(key = "email_two_factor_subject", args = arrayOf(app.name)),
            text = i18n.get(
                key = "email_two_factor_body",
                args = arrayOf(
                    app.name,
                    username,
                    code,
                    duration.toMinutes().toString()
                )
            )
        )

    private fun compose(
        to: String,
        username: String,
        token: String,
        url: String,
        subjectKey: String,
        bodyKey: String,
        duration: Duration
    ): EmailMessage {
        val link = UriComponentsBuilder.fromUriString(url)
            .queryParam("token", token)
            .build()
            .toUriString()

        val durationText = durationText(duration = duration)
        val subject = i18n.get(key = subjectKey, args = arrayOf(app.name))
        val text = i18n.get(
            key = bodyKey,
            args = arrayOf(app.name, username, link, durationText)
        )

        return EmailMessage(
            to = to,
            subject = subject,
            text = text
        )
    }

    private fun durationText(duration: Duration): String {
        val hours = duration.toHours()

        return i18n.get(
            key = if (hours == 1L) "email_duration_one" else "email_duration_other",
            args = arrayOf(hours)
        )
    }
}
