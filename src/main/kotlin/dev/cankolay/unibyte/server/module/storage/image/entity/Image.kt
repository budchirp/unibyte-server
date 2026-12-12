package dev.cankolay.unibyte.server.module.storage.image.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.*

enum class ImageTarget {
    PROFILE_PICTURE,
    APPLICATION_ICON
}

enum class ImageState {
    PENDING,
    ACTIVE,
    RETIRED
}

enum class RetirementReason {
    EXPIRED,
    SUPERSEDED,
    REMOVED,
    REPLACED
}

@Entity
@Table(
    name = "images",
    indexes = [
        Index(columnList = "owner_id,target,target_id,state"),
        Index(name = "idx_images_cleanup_at", columnList = "cleanup_at")
    ]
)
class Image(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(name = "owner_id", nullable = false)
    val ownerId: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val target: ImageTarget,

    @Column(name = "target_id", nullable = false)
    val targetId: String,

    @Column(name = "staging_key", nullable = false, unique = true)
    val stagingKey: String,

    @Column(name = "published_key", nullable = false, unique = true)
    val publishedKey: String,

    @Column(name = "content_type", nullable = false)
    val contentType: String,

    @Column(name = "content_length", nullable = false)
    val contentLength: Long,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: Instant,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var state: ImageState = ImageState.PENDING,

    @Enumerated(EnumType.STRING)
    @Column(name = "retirement_reason")
    var retirementReason: RetirementReason? = null,

    @Column(name = "cleanup_at")
    var cleanupAt: Instant? = expiresAt
)
