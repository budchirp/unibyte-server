package dev.cankolay.unibyte.server.module.email

interface EmailService {
    fun sendVerification(to: String, username: String, token: String)
}
