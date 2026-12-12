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
        find(id = id) ?: throw TokenNotFoundException()

    @Transactional(readOnly = true)
    fun find(id: String): Token? =
        tokenRepository.findById(id).orElse(null)

    @Transactional(readOnly = true)
    fun findOwned(id: String, type: TokenType, now: Instant = Instant.now()): Token? =
        find(id = id)?.takeIf {
            it.type == type &&
                    it.ownerId != null &&
                    it.expiresAt.isAfter(now)
        }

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
    fun createOwned(type: TokenType, ownerId: String, expiresAt: Instant): Token =
        tokenRepository.save(
            Token(
                type = type,
                ownerId = ownerId,
                expiresAt = expiresAt
            )
        )

    @Transactional
    fun replaceOwned(type: TokenType, ownerId: String, expiresAt: Instant): Token {
        tokenRepository.deleteAllByOwnerIdAndType(ownerId = ownerId, type = type)
        return createOwned(type = type, ownerId = ownerId, expiresAt = expiresAt)
    }

    @Transactional
    fun consume(id: String, type: TokenType, now: Instant): Boolean =
        tokenRepository.consume(id = id, type = type, now = now) == 1

    @Transactional
    fun deleteOwned(type: TokenType, ownerId: String) {
        tokenRepository.deleteAllByOwnerIdAndType(ownerId = ownerId, type = type)
    }
}
