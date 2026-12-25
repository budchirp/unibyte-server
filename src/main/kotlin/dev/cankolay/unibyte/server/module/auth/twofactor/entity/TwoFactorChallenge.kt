package dev.cankolay.unibyte.server.module.auth.twofactor.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.*

@Entity
@Table(
    name = "two_factor_challenges",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_two_factor_challenges_pending_token", columnNames = ["pending_token_id"])
    ]
)
class TwoFactorChallenge(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "method_id", nullable = false)
    val method: TwoFactorMethod,

    @Column(name = "pending_token_id", nullable = false, length = 36)
    val pendingTokenId: String,

    @Column(name = "code_hash", length = 255)
    val codeHash: String? = null,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: Instant,

    @Column(nullable = false)
    var attempts: Int = 0,

    @Column(name = "consumed_at")
    var consumedAt: Instant? = null,

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: Instant? = null,
)
