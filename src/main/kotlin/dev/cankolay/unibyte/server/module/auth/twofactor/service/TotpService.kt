package dev.cankolay.unibyte.server.module.auth.twofactor.service

import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.*
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class TotpService {
    private val random = SecureRandom()

    fun generateSecret(): String {
        val bytes = ByteArray(SECRET_BYTES)
        random.nextBytes(bytes)
        return base32Encode(bytes = bytes)
    }

    fun verify(secret: String, code: String, instant: Instant = Instant.now()): Boolean {
        if (!CODE_PATTERN.matches(code)) return false

        val counter = instant.epochSecond / PERIOD_SECONDS
        return (-1L..1L).any { offset ->
            val expected = runCatching { hotp(secret = secret, counter = counter + offset) }.getOrNull()
                ?: return@any false

            MessageDigest.isEqual(
                expected.toByteArray(StandardCharsets.UTF_8),
                code.toByteArray(StandardCharsets.UTF_8)
            )
        }
    }

    fun provisioningUri(issuer: String, account: String, secret: String): String {
        val label = encode(value = "$issuer:$account")
        val encodedIssuer = encode(value = issuer)
        return "otpauth://totp/$label?secret=$secret&issuer=$encodedIssuer&algorithm=SHA1&digits=6&period=30"
    }

    private fun hotp(secret: String, counter: Long): String {
        val key = base32Decode(secret = secret)
        val message = ByteBuffer.allocate(Long.SIZE_BYTES).putLong(counter).array()
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        val digest = mac.doFinal(message)
        val offset = digest.last().toInt() and 0x0f
        val binary = ((digest[offset].toInt() and 0x7f) shl 24) or
                ((digest[offset + 1].toInt() and 0xff) shl 16) or
                ((digest[offset + 2].toInt() and 0xff) shl 8) or
                (digest[offset + 3].toInt() and 0xff)

        return String.format(Locale.ROOT, "%06d", binary % CODE_MODULUS)
    }

    private fun base32Encode(bytes: ByteArray): String {
        val result = StringBuilder()
        var buffer = 0
        var bitsLeft = 0

        for (byte in bytes) {
            buffer = (buffer shl 8) or (byte.toInt() and 0xff)
            bitsLeft += 8

            while (bitsLeft >= 5) {
                bitsLeft -= 5
                result.append(ALPHABET[(buffer shr bitsLeft) and 0x1f])
            }
        }

        if (bitsLeft > 0) {
            result.append(ALPHABET[(buffer shl (5 - bitsLeft)) and 0x1f])
        }

        return result.toString()
    }

    private fun base32Decode(secret: String): ByteArray {
        val normalized = secret.trim().trimEnd('=').uppercase(Locale.ROOT)
        val output = ByteArrayOutputStream()
        var buffer = 0
        var bitsLeft = 0

        for (character in normalized) {
            val value = ALPHABET.indexOf(character)
            require(value >= 0)

            buffer = (buffer shl 5) or value
            bitsLeft += 5

            if (bitsLeft >= 8) {
                bitsLeft -= 8
                output.write((buffer shr bitsLeft) and 0xff)
            }
        }

        return output.toByteArray()
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")

    private companion object {
        const val SECRET_BYTES = 20
        const val PERIOD_SECONDS = 30L
        const val CODE_MODULUS = 1_000_000
        const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        val CODE_PATTERN = Regex("^\\d{6}$")
    }
}
