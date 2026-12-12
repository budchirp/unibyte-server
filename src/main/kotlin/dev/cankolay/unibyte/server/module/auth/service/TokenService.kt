package dev.cankolay.unibyte.server.module.auth.service

import dev.cankolay.unibyte.server.module.auth.entity.Token
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.exception.TokenNotFoundException
import dev.cankolay.unibyte.server.module.auth.repository.TokenRepository
import dev.cankolay.unibyte.server.module.security.PermissionKeys
import dev.cankolay.unibyte.server.module.security.exception.InvalidPermissionsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class TokenService(
    private val tokenRepository: TokenRepository
) {
    @Transactional(readOnly = true)
    fun get(id: String): Token =
        tokenRepository.findById(id).orElseThrow { TokenNotFoundException() }

    @Transactional
    fun create(
        type: TokenType = TokenType.SESSION,
        permissionKeys: Set<String> = setOf(PermissionKeys.WILDCARD)
    ): Token {
        if (permissionKeys.isEmpty() || !PermissionKeys.ALL.containsAll(elements = permissionKeys)) {
            throw InvalidPermissionsException()
        }

        return tokenRepository.save(
            Token(
                permissions = permissionKeys.toMutableSet(),
                type = type
            )
        )
    }

    @Transactional
    fun createSecurity(ownerId: String, expiresAt: Instant): Token = tokenRepository.save(
        Token(
            type = TokenType.SECURITY,
            ownerId = ownerId,
            expiresAt = expiresAt
        )
    )

    @Transactional
    fun consumeSecurity(id: String, now: Instant): Boolean =
        tokenRepository.consume(id = id, type = TokenType.SECURITY, now = now) == 1

    @Transactional
    fun createVerification(ownerId: String, expiresAt: Instant): Token = tokenRepository.save(
        Token(
            type = TokenType.EMAIL,
            ownerId = ownerId,
            expiresAt = expiresAt
        )
    )

    @Transactional
    fun consumeVerification(id: String, now: Instant): Boolean =
        tokenRepository.consume(id = id, type = TokenType.EMAIL, now = now) == 1
}
