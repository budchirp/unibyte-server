package dev.cankolay.unibyte.server.module.email.model

data class EmailMessage(
    val to: String,
    val subject: String,
    val text: String
)
