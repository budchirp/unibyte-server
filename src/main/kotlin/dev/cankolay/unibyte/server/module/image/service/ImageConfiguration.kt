package dev.cankolay.unibyte.server.module.image.service

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import java.time.Clock

@Configuration
@EnableScheduling
class ImageConfiguration {
    @Bean
    fun imageClock(): Clock = Clock.systemUTC()
}
