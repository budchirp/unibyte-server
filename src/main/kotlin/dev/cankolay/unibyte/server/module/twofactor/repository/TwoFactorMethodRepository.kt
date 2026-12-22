package dev.cankolay.unibyte.server.module.twofactor.repository

import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethod
import dev.cankolay.unibyte.server.module.twofactor.entity.TwoFactorMethodType
import org.springframework.data.jpa.repository.JpaRepository

interface TwoFactorMethodRepository : JpaRepository<TwoFactorMethod, String> {
    fun findAllByUserIdAndConfirmedAtIsNotNull(userId: String): List<TwoFactorMethod>

    fun existsByUserIdAndConfirmedAtIsNotNull(userId: String): Boolean

    fun findByIdAndUserId(id: String, userId: String): TwoFactorMethod?

    fun findByUserIdAndTypeAndConfirmedAtIsNull(
        userId: String,
        type: TwoFactorMethodType
    ): TwoFactorMethod?

    fun findByUserIdAndTypeAndConfirmedAtIsNotNull(
        userId: String,
        type: TwoFactorMethodType
    ): TwoFactorMethod?

    fun findByIdAndUserIdAndTypeAndConfirmedAtIsNull(
        id: String,
        userId: String,
        type: TwoFactorMethodType
    ): TwoFactorMethod?
}
