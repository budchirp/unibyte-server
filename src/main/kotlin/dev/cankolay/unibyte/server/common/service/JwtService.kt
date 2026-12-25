package dev.cankolay.unibyte.server.common.service

import dev.cankolay.unibyte.server.common.model.JwtPayload
import dev.cankolay.unibyte.server.common.model.JwtPurpose
import dev.cankolay.unibyte.server.common.properties.jwt.JwtProperties
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.entity.Token
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.time.Instant
import java.util.*

@Service
class JwtService(private val properties: JwtProperties) {
    private val key = run {
        val secret = properties.secret.toByteArray(StandardCharsets.UTF_8)
        require(value = secret.size >= MIN_SECRET_BYTES) {
            "JWT secret must be at least $MIN_SECRET_BYTES bytes"
        }
        Keys.hmacShaKeyFor(secret)
    }

    init {
        require(value = properties.issuer.isNotBlank()) { "JWT issuer must be configured" }
        require(value = properties.audience.isNotBlank()) { "JWT audience must be configured" }
    }

    fun extract(jwt: String?): String? {
        val parts = jwt?.trim()?.split(Regex("\\s+"), limit = 2) ?: return null
        return parts
            .takeIf { it.size == 2 && it[0].equals("Bearer", ignoreCase = true) }
            ?.get(index = 1)
            ?.takeIf(String::isNotBlank)
    }

    fun generateAccessToken(
        userId: String,
        token: Token,
        duration: Duration = Ttl.ACCESS_TOKEN
    ): String = generate(
        userId = userId,
        token = token,
        purpose = JwtPurpose.ACCESS,
        duration = duration
    )

    fun generateSecurityToken(
        userId: String,
        token: Token,
        duration: Duration = Ttl.SECURITY_TOKEN
    ): String = generate(
        userId = userId,
        token = token,
        purpose = JwtPurpose.SECURITY,
        duration = duration
    )

    fun generateTwoFactorToken(
        userId: String,
        duration: Duration = Ttl.TWO_FACTOR_PENDING
    ): String = generate(
        userId = userId,
        token = null,
        purpose = JwtPurpose.TWO_FACTOR_PENDING,
        duration = duration,
        id = UUID.randomUUID().toString()
    )

    fun parse(jwt: String): JwtPayload? {
        val claims = try {
            Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer)
                .requireAudience(properties.audience)
                .build()
                .parseSignedClaims(jwt)
                .payload
        } catch (_: JwtException) {
            return null
        } catch (_: IllegalArgumentException) {
            return null
        }

        val user = claims[USER_CLAIM]?.toString() ?: return null
        if (user.isBlank()) return null

        val type = try {
            claims[TYPE_CLAIM]?.toString()?.let(TokenType::valueOf)
        } catch (_: IllegalArgumentException) {
            return null
        }

        val purpose = JwtPurpose.fromClaim(claim = claims[PURPOSE_CLAIM]?.toString().orEmpty())
            ?: return null

        return JwtPayload(
            user = user,
            id = claims[ID_CLAIM]?.toString(),
            type = type,
            purpose = purpose
        )
    }

    private fun generate(
        userId: String,
        token: Token?,
        purpose: JwtPurpose,
        duration: Duration,
        issuedAt: Instant = Instant.now(),
        id: String? = token?.id
    ): String {
        val builder = Jwts.builder()
            .claim(USER_CLAIM, userId)
            .claim(PURPOSE_CLAIM, purpose.claim)
            .issuer(properties.issuer)
            .audience()
            .add(properties.audience)
            .and()

        if (id != null) {
            builder.claim(ID_CLAIM, id)
        }

        if (token != null) {
            builder.claim(TYPE_CLAIM, token.type.name)
        }

        return builder
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(issuedAt.plus(duration)))
            .signWith(key)
            .compact()
    }

    companion object {
        private const val MIN_SECRET_BYTES = 32
        private const val ID_CLAIM = "id"
        private const val USER_CLAIM = "user"
        private const val TYPE_CLAIM = "type"
        private const val PURPOSE_CLAIM = "purpose"
    }
}
