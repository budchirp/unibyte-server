package dev.cankolay.unibyte.server.module.auth.twofactor.repository

import dev.cankolay.unibyte.server.module.auth.twofactor.entity.TwoFactorChallenge
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface TwoFactorChallengeRepository : JpaRepository<TwoFactorChallenge, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findByPendingTokenId(pendingTokenId: String): TwoFactorChallenge?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findByIdAndPendingTokenId(id: String, pendingTokenId: String): TwoFactorChallenge?

    @Modifying(flushAutomatically = true)
    @Query(
        "update TwoFactorChallenge challenge " +
                "set challenge.consumedAt = :now " +
                "where challenge.id = :id " +
                "and challenge.pendingTokenId = :pendingTokenId " +
                "and challenge.consumedAt is null " +
                "and challenge.expiresAt > :now"
    )
    fun consume(
        @Param("id") id: String,
        @Param("pendingTokenId") pendingTokenId: String,
        @Param("now") now: Instant
    ): Int

    @Modifying(flushAutomatically = true)
    @Query("delete from TwoFactorChallenge challenge where challenge.expiresAt < :cutoff")
    fun deleteAllByExpiresAtBefore(@Param("cutoff") cutoff: Instant): Int
}
