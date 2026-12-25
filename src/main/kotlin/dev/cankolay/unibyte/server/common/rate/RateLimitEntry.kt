package dev.cankolay.unibyte.server.common.rate

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(
    name = "rate_limits",
    indexes = [Index(name = "idx_rate_limits_expires_at", columnList = "expires_at")]
)
class RateLimitEntry(
    @Id
    @Column(name = "bucket_key", length = 512)
    val key: String,

    @Column(nullable = false)
    var attempts: Int,

    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant
)
