package dev.cankolay.unibyte.server.module.application.entity

import dev.cankolay.unibyte.server.module.storage.image.entity.Image
import dev.cankolay.unibyte.server.module.user.entity.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.DynamicUpdate
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.*

@Entity
@DynamicUpdate
@Table(name = "applications")
class Application(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false, length = 100)
    var name: String,

    @Column(nullable = false, length = 500)
    var description: String,

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "icon_id")
    var icon: Image? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val owner: User,

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: Instant? = null,
)
