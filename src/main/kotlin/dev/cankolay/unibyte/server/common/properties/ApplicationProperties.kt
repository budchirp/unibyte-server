package dev.cankolay.unibyte.server.common.properties

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "app")
data class ApplicationProperties(
    var name: String = "",
    var url: String = ""
)
