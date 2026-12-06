package dev.cankolay.unibyte.server.module.connection.repository

import dev.cankolay.unibyte.server.module.connection.entity.Connection
import org.springframework.data.jpa.repository.JpaRepository

interface ConnectionRepository : JpaRepository<Connection, Long> {
    fun findByApplicationIdAndUserId(applicationId: String, userId: String): Connection?
    fun findAllByApplicationId(applicationId: String): List<Connection>
    fun findAllByApplicationOwnerId(ownerId: String): List<Connection>
    fun findByTokenIdAndUserId(tokenId: String, userId: String): Connection?

    fun findAllByUserId(userId: String): List<Connection>
}
