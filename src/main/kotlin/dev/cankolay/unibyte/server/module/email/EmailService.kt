package dev.cankolay.unibyte.server.module.email

import dev.cankolay.unibyte.server.module.email.model.EmailMessage

interface EmailService {
    fun send(message: EmailMessage)
}
