package dev.cankolay.unibyte.server.module.user.repository

import dev.cankolay.unibyte.server.module.user.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface UserRepository : JpaRepository<User, String> {
    fun existsByEmailOrUsername(email: String, username: String): Boolean

    fun findByEmail(email: String): User?

    fun findByEmailIgnoreCase(email: String): User?

    fun findByUsername(username: String): User?

    fun findAllByVerifiedAtIsNullAndCreatedAtBefore(createdAt: Instant): List<User>
}
