package dev.cankolay.unibyte.server.module.storage.image.service

import dev.cankolay.unibyte.server.module.application.entity.Application
import dev.cankolay.unibyte.server.module.application.exception.ApplicationNotFoundException
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.model.LockedImageTarget
import dev.cankolay.unibyte.server.module.user.entity.User
import dev.cankolay.unibyte.server.module.user.exception.UserNotFoundException
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import org.springframework.stereotype.Component

@Component
class ImageTargets(private val em: EntityManager) {
    fun lockOwner(ownerId: String): User {
        val user = em.find(User::class.java, ownerId) ?: throw UserNotFoundException()

        if (em.getLockMode(user) != LockModeType.PESSIMISTIC_WRITE) {
            em.refresh(user, LockModeType.PESSIMISTIC_WRITE)
            em.refresh(user.profile)
        }

        return user
    }

    fun lock(ownerId: String, target: ImageTarget, targetId: String): LockedImageTarget {
        val user = lockOwner(ownerId = ownerId)

        return when (target) {
            ImageTarget.PROFILE_PICTURE -> {
                if (targetId != ownerId) {
                    throw UserNotFoundException()
                }

                LockedImageTarget(
                    current = { user.profile.picture },
                    attach = { user.profile.picture = it }
                )
            }

            ImageTarget.APPLICATION_ICON -> {
                val app = em.find(Application::class.java, targetId)
                    ?: throw ApplicationNotFoundException()

                if (em.getLockMode(app) != LockModeType.PESSIMISTIC_WRITE) {
                    em.refresh(app, LockModeType.PESSIMISTIC_WRITE)
                }

                if (app.owner.id != ownerId) {
                    throw ApplicationNotFoundException()
                }

                LockedImageTarget(
                    current = { app.icon },
                    attach = { app.icon = it }
                )
            }
        }
    }
}
