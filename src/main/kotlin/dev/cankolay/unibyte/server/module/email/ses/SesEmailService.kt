package dev.cankolay.unibyte.server.module.email.ses

import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.common.properties.ApplicationProperties
import dev.cankolay.unibyte.server.common.properties.aws.AwsProperties
import dev.cankolay.unibyte.server.common.rate.RateLimitPolicy
import dev.cankolay.unibyte.server.common.rate.RateLimiter
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.email.model.EmailMessage
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import software.amazon.awssdk.core.exception.SdkException
import software.amazon.awssdk.services.sesv2.SesV2Client
import software.amazon.awssdk.services.sesv2.model.*
import java.util.*

@Service
class SesEmailService(
    private val client: SesV2Client,
    private val aws: AwsProperties,
    private val application: ApplicationProperties,
    private val rateLimiter: RateLimiter
) : EmailService {
    override fun send(message: EmailMessage) {
        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_RECIPIENT,
            key = "email:recipient:${message.to.trim().lowercase(Locale.ROOT)}"
        )

        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_GLOBAL_HOURLY,
            key = "email:global:hourly"
        )

        rateLimiter.enforce(
            policy = RateLimitPolicy.EMAIL_GLOBAL_DAILY,
            key = "email:global:daily"
        )

        val request = SendEmailRequest.builder()
            .fromEmailAddress("${application.name} <${aws.ses.fromAddress}>")
            .destination(Destination.builder().toAddresses(message.to).build())
            .content(
                EmailContent.builder()
                    .simple(
                        Message.builder()
                            .subject(Content.builder().data(message.subject).charset(CHARSET).build())
                            .body(
                                Body.builder()
                                    .text(Content.builder().data(message.text).charset(CHARSET).build())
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
