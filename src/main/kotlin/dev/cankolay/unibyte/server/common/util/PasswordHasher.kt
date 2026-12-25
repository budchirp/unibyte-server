package dev.cankolay.unibyte.server.common.util

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.stereotype.Component

@Component
class PasswordHasher {
    private val encoder = Argon2PasswordEncoder(
        16,
        32,
        1,
        65536,
        4
    )

    private val dummy = encoder.encode("unused-password")

    fun hash(password: String): String = requireNotNull(encoder.encode(password))

    fun matches(password: String, encoded: String?): Boolean =
        encoder.matches(password, encoded ?: dummy)
}
