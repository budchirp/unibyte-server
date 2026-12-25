package dev.cankolay.unibyte.server.module.user.repository

import dev.cankolay.unibyte.server.module.user.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface UserRepository : JpaRepository<User, String> {
    fun existsByEmailIgnoreCaseOrUsernameIgnoreCase(email: String, username: String): Boolean

    fun findByEmailIgnoreCase(email: String): User?

    fun findByUsername(username: String): User?

    fun findAllByVerifiedAtIsNullAndCreatedAtBefore(createdAt: Instant): List<User>
}
