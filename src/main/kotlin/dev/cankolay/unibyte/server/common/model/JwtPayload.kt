package dev.cankolay.unibyte.server.common.model

import dev.cankolay.unibyte.server.module.auth.entity.TokenType

enum class JwtPurpose(val claim: String) {
    ACCESS("ACCESS"),
    SECURITY("SECURITY"),
    TWO_FACTOR_PENDING("2fa_pending");

    companion object {
        fun fromClaim(claim: String): JwtPurpose? = entries.firstOrNull { it.claim == claim }
    }
}

data class JwtPayload(
    val user: String,
    val id: String?,
    val type: TokenType?,
    val purpose: JwtPurpose,
)
