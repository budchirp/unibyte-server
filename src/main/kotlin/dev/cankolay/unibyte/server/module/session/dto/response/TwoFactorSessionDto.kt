package dev.cankolay.unibyte.server.module.session.dto.response

data class TwoFactorSessionDto(
    val required: Boolean = false,
    val token: String? = null
)
