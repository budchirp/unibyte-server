package dev.cankolay.unibyte.server.module.storage.s3

import dev.cankolay.unibyte.server.module.storage.ObjectChangedException
import dev.cankolay.unibyte.server.module.storage.ObjectMetadata
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import dev.cankolay.unibyte.server.module.storage.SignedUpload
import dev.cankolay.unibyte.server.module.storage.exception.ObjectStorageException
import org.springframework.stereotype.Component
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.*
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.net.URI
import java.time.Duration
import java.time.Instant

@Component
class S3ObjectStorage(
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner,
    private val properties: S3Properties
) : ObjectStorage {
    override fun presign(
        key: String,
        contentType: String,
        contentLength: Long,
        expiresAt: Instant
    ): SignedUpload = storageCall {
        val put = PutObjectRequest.builder()
            .bucket(properties.bucket)
            .key(key)
            .contentType(contentType)
            .contentLength(contentLength)
            .build()

        val signed = s3Presigner.presignPutObject(
            PutObjectPresignRequest.builder()
                .signatureDuration(Duration.between(Instant.now(), expiresAt))
                .putObjectRequest(put)
                .build()
        )

        val headers = signed.signedHeaders().filterKeys { !it.equals("host", ignoreCase = true) }.toMutableMap()

        headers["content-type"] = listOf(contentType)
        headers["content-length"] = listOf(contentLength.toString())

        SignedUpload(signed.url().toURI(), headers, signed.expiration())
    }

    override fun metadata(key: String): ObjectMetadata? = storageCall {
        try {
            val head = s3Client.headObject(HeadObjectRequest.builder().bucket(properties.bucket).key(key).build())

            ObjectMetadata(head.contentType(), head.contentLength(), head.eTag())
        } catch (e: S3Exception) {
            if (e.statusCode() == 404) null else throw e
        }
    }

    override fun publish(source: String, destination: String, etag: String, contentType: String) = storageCall {
        try {
            s3Client.copyObject(
                CopyObjectRequest.builder()
                    .destinationBucket(properties.bucket)
                    .destinationKey(destination)
                    .sourceBucket(properties.bucket)
                    .sourceKey(source)
                    .copySourceIfMatch(etag)
                    .metadataDirective(MetadataDirective.REPLACE)
                    .contentType(contentType)
                    .build()
            )

            Unit
        } catch (e: S3Exception) {
            if (e.statusCode() == 412 || e.statusCode() == 404) {
                throw ObjectChangedException()
            }

            throw e
        }
    }

    override fun url(key: String): URI {
        val base = properties.publicBaseUrl?.toString()?.takeIf { it.isNotBlank() }?.trimEnd('/')
            ?: properties.endpoint?.toString()?.takeIf { it.isNotBlank() }?.trimEnd('/')
                ?.let { "$it/${properties.bucket}" }
            ?: "https://${properties.bucket}.s3.${properties.region}.amazonaws.com"

        return URI.create("$base/$key")
    }

    override fun delete(key: String) = storageCall {
        try {
            s3Client.deleteObject(
                DeleteObjectRequest.builder()
                    .bucket(properties.bucket)
                    .key(key)
                    .build()
            )

            Unit
        } catch (e: S3Exception) {
            if (e.statusCode() != 404) throw e
        }
    }

    private fun <T> storageCall(action: () -> T): T = try {
        action()
    } catch (e: ObjectChangedException) {
        throw e
    } catch (e: Exception) {
        throw ObjectStorageException("Object storage operation failed", e)
    }
}
