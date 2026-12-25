package dev.cankolay.unibyte.server.module.auth.entity

import dev.cankolay.unibyte.server.common.util.Ttl
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.*

enum class TokenType {
    SESSION,
    CONNECTION,
    SECURITY,
    EMAIL,
    PASSWORD_RESET
}

@Entity
@Table(
    name = "tokens",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_tokens_owner_type", columnNames = ["owner_id", "type"])
    ]
)
class Token(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    val type: TokenType = TokenType.SESSION,

    @Column(name = "owner_id", length = 36)
    val ownerId: String? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "token_permissions",
        joinColumns = [JoinColumn(name = "token_id")]
    )
    @Column(name = "permission", nullable = false)
    val permissions: MutableSet<String> = mutableSetOf(),

    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant = defaultExpiresAt(),

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: Instant? = null,
) {
    fun grant(permissionKeys: Set<String>) {
        permissions.clear()
        permissions.addAll(elements = permissionKeys)
        expiresAt = defaultExpiresAt()
    }

    companion object {
        fun defaultExpiresAt(): Instant = Instant.now().plus(Ttl.ACCESS_TOKEN)
    }
}
