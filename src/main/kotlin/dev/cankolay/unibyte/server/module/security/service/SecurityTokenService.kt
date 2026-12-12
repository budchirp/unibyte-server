package dev.cankolay.unibyte.server.module.security.service

import dev.cankolay.unibyte.server.common.exception.RateLimitedException
import dev.cankolay.unibyte.server.common.model.JwtPurpose
import dev.cankolay.unibyte.server.common.service.JwtService
import dev.cankolay.unibyte.server.common.service.RateLimiter
import dev.cankolay.unibyte.server.common.util.Encryptor
import dev.cankolay.unibyte.server.common.util.Ttl
import dev.cankolay.unibyte.server.module.auth.entity.Token
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.security.exception.InvalidSecurityTokenException
import dev.cankolay.unibyte.server.module.session.exception.InvalidPasswordException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class SecurityTokenService(
    private val jwtService: JwtService,
    private val encryptor: Encryptor,
    private val auth: AuthService,
    private val tokenService: TokenService,
    private val rateLimiter: RateLimiter
) {

    @Transactional
    fun create(password: String): String {
        auth.validateSession()

        val user = auth.user()

        val key = "security-token:${user.id}"
        if (!rateLimiter.check(key = key)) {
            throw RateLimitedException()
        }

        if (!encryptor.check(password = password, encrypted = user.password)) {
            throw InvalidPasswordException()
        }

        val expiresAt = Instant.now().plus(Ttl.SECURITY_TOKEN)
        val token = tokenService.createOwned(
            type = TokenType.SECURITY,
            ownerId = user.id,
            expiresAt = expiresAt
        )

        rateLimiter.reset(key = key)

        return jwtService.generateSecurityToken(
            userId = user.id,
            token = token,
            duration = Ttl.SECURITY_TOKEN
        )
    }

    @Transactional(readOnly = true)
    fun verify(jwt: String) {
        auth.validateSession()

        validate(jwt = jwt)
    }

    @Transactional
    fun consume(jwt: String) {
        auth.validateSession()

        val token = validate(jwt = jwt)
        if (!tokenService.consume(id = token.id, type = TokenType.SECURITY, now = Instant.now())) {
            throw InvalidSecurityTokenException()
        }
    }

    private fun validate(jwt: String): Token {
        val userId = auth.id()
        val payload = jwtService.parse(jwt = jwt)
            ?.takeIf {
                it.purpose == JwtPurpose.SECURITY &&
                        it.user == userId &&
                        it.type == TokenType.SECURITY
            }

        val tokenId = payload?.id
            ?.takeIf(String::isNotBlank)
            ?: throw InvalidSecurityTokenException()

        val token = tokenService.find(id = tokenId)
            ?: throw InvalidSecurityTokenException()

        val valid = token.type == TokenType.SECURITY &&
                token.ownerId == userId &&
                token.expiresAt.isAfter(Instant.now())

        if (!valid) {
            throw InvalidSecurityTokenException()
        }

        return token
    }
}