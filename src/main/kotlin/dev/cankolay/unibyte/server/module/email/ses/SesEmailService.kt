package dev.cankolay.unibyte.server.module.email.ses

import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.common.properties.AppProperties
import dev.cankolay.unibyte.server.common.properties.aws.AwsProperties
import dev.cankolay.unibyte.server.common.service.I18nService
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.email.EmailService
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.util.UriComponentsBuilder
import software.amazon.awssdk.core.exception.SdkException
import software.amazon.awssdk.services.sesv2.SesV2Client
import software.amazon.awssdk.services.sesv2.model.*

@Service
class SesEmailService(
    private val client: SesV2Client,
    private val aws: AwsProperties,
    private val app: AppProperties,
    private val i18n: I18nService
) : EmailService {
    override fun sendVerification(to: String, username: String, token: String) {
        val link = UriComponentsBuilder.fromUriString(aws.ses.verificationUrl)
            .queryParam("token", token)
            .build()
            .toUriString()

        val hours = Ttl.EMAIL_VERIFICATION.toHours()
        val duration = i18n.get(
            key = if (hours == 1L) "email_verification_duration_one" else "email_verification_duration_other",
            args = arrayOf(hours)
        )
        val subject = i18n.get(
            key = "email_verification_subject",
            args = arrayOf(app.name)
        )
        val text = i18n.get(
            key = "email_verification_body",
            args = arrayOf(app.name, username, link, duration)
        )

        val request = SendEmailRequest.builder()
            .fromEmailAddress("${app.name} <${aws.ses.fromAddress}>")
            .destination(Destination.builder().toAddresses(to).build())
            .content(
                EmailContent.builder()
                    .simple(
                        Message.builder()
                            .subject(Content.builder().data(subject).charset(CHARSET).build())
                            .body(
                                Body.builder()
                                    .text(Content.builder().data(text).charset(CHARSET).build())
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        try {
            client.sendEmail(request)
        } catch (exception: SdkException) {
            throw ApiException(
                status = HttpStatus.BAD_GATEWAY,
                code = "email_delivery_failed",
                cause = exception
            )
        }
    }

    private companion object {
        const val CHARSET = "UTF-8"
    }
}
