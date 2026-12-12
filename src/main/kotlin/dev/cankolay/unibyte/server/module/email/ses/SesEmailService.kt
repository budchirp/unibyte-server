package dev.cankolay.unibyte.server.module.email.ses

import dev.cankolay.unibyte.server.common.exception.ApiException
import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.properties.AppProperties
import dev.cankolay.unibyte.server.common.properties.aws.AwsProperties
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.module.email.EmailService
import dev.cankolay.unibyte.server.module.email.model.EmailMessage
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import software.amazon.awssdk.core.exception.SdkException
import software.amazon.awssdk.services.sesv2.SesV2Client
import software.amazon.awssdk.services.sesv2.model.*
import java.time.Duration
import java.util.*

@Service
class SesEmailService(
    private val client: SesV2Client,
    private val aws: AwsProperties,
    private val app: AppProperties,
    private val rateLimiter: RateLimiter
) : EmailService {
    override fun send(message: EmailMessage) {
        enforceRateLimits(to = message.to)

        val request = SendEmailRequest.builder()
            .fromEmailAddress("${app.name} <${aws.ses.fromAddress}>")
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

    private fun enforceRateLimits(to: String) {
        val recipient = to.trim().lowercase(Locale.ROOT)

        if (!rateLimiter.check(
                key = "email:global:hourly",
                limit = 100,
                window = Duration.ofHours(1)
            )
        ) {
            throw RateLimitedException()
        }

        if (!rateLimiter.check(
                key = "email:global:daily",
                limit = 500,
                window = Duration.ofDays(1)
            )
        ) {
            throw RateLimitedException()
        }

        if (!rateLimiter.check(
                key = "email:recipient:$recipient",
                limit = 5,
                window = Duration.ofHours(1)
            )
        ) {
            throw RateLimitedException()
        }
    }

    private companion object {
        const val CHARSET = "UTF-8"
    }
}
