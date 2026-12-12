package dev.cankolay.unibyte.server.common.properties.storage

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import java.time.Duration

@Component
@ConfigurationProperties(prefix = "app.storage.images")
data class ImageProperties(
    var cleanupDelay: Duration = Duration.ofMinutes(1),
    var cleanupInitialDelay: Duration = Duration.ofMinutes(1)
)
