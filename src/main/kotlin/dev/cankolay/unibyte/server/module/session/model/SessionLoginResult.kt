package dev.cankolay.unibyte.server.module.session.model

sealed interface SessionLoginResult {
    data class Authenticated(val token: String) : SessionLoginResult

    data class TwoFactorRequired(val pendingToken: String) : SessionLoginResult
}
