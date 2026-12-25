package dev.cankolay.unibyte.server.module.auth.twofactor.entity

import dev.cankolay.unibyte.server.module.user.entity.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.*

enum class TwoFactorMethodType {
    TOTP,
    EMAIL
}

@Entity
@Table(
    name = "two_factor_methods",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_two_factor_methods_user_type", columnNames = ["user_id", "type"])
    ]
)
class TwoFactorMethod(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: TwoFactorMethodType,

    @Column(length = 64)
    var secret: String? = null,

    @Column(name = "confirmed_at")
    var confirmedAt: Instant? = null,

    @OneToMany(mappedBy = "method", cascade = [CascadeType.REMOVE], orphanRemoval = true)
    val challenges: MutableSet<TwoFactorChallenge> = mutableSetOf(),

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: Instant? = null,
)
