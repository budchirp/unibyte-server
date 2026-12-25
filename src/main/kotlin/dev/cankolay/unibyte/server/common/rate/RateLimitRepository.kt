package dev.cankolay.unibyte.server.common.rate

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.time.OffsetDateTime

interface RateLimitRepository : JpaRepository<RateLimitEntry, String> {
    @Modifying(flushAutomatically = true)
    @Query(
        value = "insert into rate_limits (bucket_key, attempts, expires_at) " +
                "values (:key, 0, :now) " +
                "on conflict (bucket_key) do nothing",
        nativeQuery = true
    )
    fun insertIfAbsent(
        @Param("key") key: String,
        @Param("now") now: OffsetDateTime
    ): Int

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select entry from RateLimitEntry entry where entry.key = :key")
    fun lockByKey(@Param("key") key: String): RateLimitEntry?

    @Modifying(flushAutomatically = true)
    @Query("delete from RateLimitEntry entry where entry.key = :key")
    fun deleteByKey(@Param("key") key: String): Int

    @Modifying(flushAutomatically = true)
    @Query("delete from RateLimitEntry entry where entry.expiresAt <= :now")
    fun deleteExpired(@Param("now") now: Instant): Int
}
