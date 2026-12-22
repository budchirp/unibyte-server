package dev.cankolay.unibyte.server.module.session.service

import dev.cankolay.unibyte.server.common.model.UserAgent
import dev.cankolay.unibyte.server.common.service.JwtService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.session.entity.Session
import dev.cankolay.unibyte.server.module.session.repository.SessionRepository
import dev.cankolay.unibyte.server.module.user.entity.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SessionIssuer(
    private val sessionRepository: SessionRepository,
    private val tokenService: TokenService,
    private val jwtService: JwtService
) {
    @Transactional
    fun issue(user: User, userAgent: UserAgent, ip: String): String {
        val token = tokenService.create()
        val session = sessionRepository.save(
            Session(
                token = token,

                ip = ip,

                device = userAgent.device,
                platform = userAgent.platform,

                os = userAgent.os,
                browser = userAgent.browser,

                user = user
            )
        )

        return jwtService.generateAccessToken(userId = user.id, token = session.token)
    }
}
