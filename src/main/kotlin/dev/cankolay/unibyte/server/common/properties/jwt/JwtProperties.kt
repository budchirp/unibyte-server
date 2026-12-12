package dev.cankolay.unibyte.server.common.properties.jwt

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "app.jwt")
data class JwtProperties(
    var secret: String = "",
    var issuer: String = "",
    var audience: String = ""
)
