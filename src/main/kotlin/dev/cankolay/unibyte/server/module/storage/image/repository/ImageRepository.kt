package dev.cankolay.unibyte.server.module.storage.image.repository

import dev.cankolay.unibyte.server.module.storage.image.entity.Image
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageState
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import jakarta.persistence.LockModeType
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface ImageRepository : JpaRepository<Image, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Image i where i.id = :id")
    fun lockById(id: String): Image?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findAllByOwnerIdAndTargetAndTargetIdAndState(
        ownerId: String,
        target: ImageTarget,
        targetId: String,
        state: ImageState
    ): List<Image>

    @Query("select i.id from Image i where i.cleanupAt <= :now order by i.cleanupAt")
    fun findCleanupIds(now: Instant, pageable: Pageable): List<String>
}
