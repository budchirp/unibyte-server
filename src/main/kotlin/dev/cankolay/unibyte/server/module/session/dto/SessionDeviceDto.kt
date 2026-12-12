package dev.cankolay.unibyte.server.module.session.dto

import dev.cankolay.unibyte.server.common.model.UserAgentPlatform

data class SessionDeviceDto(
    val name: String,
    val platform: UserAgentPlatform,
    val os: String,
)
