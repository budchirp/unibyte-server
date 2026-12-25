package dev.cankolay.unibyte.server.config

import dev.cankolay.unibyte.server.common.properties.aws.AwsProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.sesv2.SesV2Client

@Configuration
class AwsConfig(private val properties: AwsProperties) {
    init {
        require(value = properties.region.isNotBlank()) { "AWS region is not configured" }
        require(value = properties.s3.bucket.isNotBlank()) { "S3 bucket is not configured" }

        require(value = properties.ses.fromAddress.isNotBlank()) { "MAIL_FROM is not configured" }
        require(value = properties.ses.verificationUrl.isNotBlank()) { "app.aws.ses.verification-url is not configured" }
        require(value = properties.ses.passwordResetUrl.isNotBlank()) { "app.aws.ses.password-reset-url is not configured" }

        require(value = properties.accessKeyId.isNullOrBlank() == properties.secretAccessKey.isNullOrBlank()) {
            "AWS access key ID and secret access key must be configured together"
        }
    }

    @Bean
    fun awsCredentialsProvider(): AwsCredentialsProvider {
        val accessKey = properties.accessKeyId
        val secretKey = properties.secretAccessKey

        return if (!accessKey.isNullOrBlank() && !secretKey.isNullOrBlank()) {
            StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
        } else {
            DefaultCredentialsProvider.create()
        }
    }

    @Bean
    fun s3Client(credentials: AwsCredentialsProvider): S3Client {
        val builder = S3Client.builder()
            .region(Region.of(properties.region))
            .credentialsProvider(credentials)

        properties.s3.endpoint?.takeIf { it.toString().isNotBlank() }?.let {
            builder.endpointOverride(it)
            builder.serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build()
            )
        }

        return builder.build()
    }

    @Bean
    fun s3Presigner(credentials: AwsCredentialsProvider): S3Presigner {
        val builder = S3Presigner.builder()
            .region(Region.of(properties.region))
            .credentialsProvider(credentials)

        properties.s3.endpoint?.takeIf { it.toString().isNotBlank() }?.let {
            builder.endpointOverride(it)
            builder.serviceConfiguration(
                S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build()
            )
        }

        return builder.build()
    }

    @Bean
    fun sesV2Client(credentials: AwsCredentialsProvider): SesV2Client = SesV2Client.builder()
        .region(Region.of(properties.region))
        .credentialsProvider(credentials)
        .build()
}
