package dev.cankolay.unibyte.server.module.connection.service

import dev.cankolay.unibyte.server.common.service.JwtService
import dev.cankolay.unibyte.server.module.application.exception.ApplicationNotFoundException
import dev.cankolay.unibyte.server.module.application.repository.ApplicationRepository
import dev.cankolay.unibyte.server.module.auth.entity.TokenType
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.auth.service.TokenService
import dev.cankolay.unibyte.server.module.connection.entity.Connection
import dev.cankolay.unibyte.server.module.connection.exception.ConnectionNotFoundException
import dev.cankolay.unibyte.server.module.connection.repository.ConnectionRepository
import dev.cankolay.unibyte.server.module.security.PermissionKeys
import dev.cankolay.unibyte.server.module.security.exception.InsufficientPermissionsException
import dev.cankolay.unibyte.server.module.security.exception.InvalidPermissionsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ConnectionService(
    private val applicationRepository: ApplicationRepository,
    private val connectionRepository: ConnectionRepository,
    private val auth: AuthService,
    private val jwtService: JwtService,
    private val tokenService: TokenService
) {
    @Transactional
    fun connect(applicationId: String, permissions: Set<String>): String {
        if (permissions.isEmpty() || PermissionKeys.WILDCARD in permissions) {
            throw InvalidPermissionsException()
        }

        auth.validateSession()

        if (!auth.permissions().containsAll(elements = permissions)) {
            throw InsufficientPermissionsException()
        }

        val user = auth.user()
        val application = applicationRepository.findById(applicationId)
            .orElseThrow { ApplicationNotFoundException() }

        connectionRepository.findByApplicationIdAndUserId(applicationId = applicationId, userId = user.id)?.let {
            it.token.grant(permissionKeys = permissions)
            return jwtService.generateAccessToken(userId = user.id, token = it.token)
        }

        val token = tokenService.create(type = TokenType.CONNECTION, permissionKeys = permissions)
        connectionRepository.save(
            Connection(
                application = application,
                user = user,
                token = token
            )
        )

        return jwtService.generateAccessToken(userId = user.id, token = token)
    }

    @Transactional(readOnly = true)
    fun getAll(): List<Connection> {
        auth.validateSession()
        return connectionRepository.findAllByUserId(userId = auth.id())
    }

    @Transactional(readOnly = true)
    fun get(tokenId: String): Connection {
        auth.validateSession()
        return connectionRepository.findByTokenIdAndUserId(tokenId = tokenId, userId = auth.id())
            ?: throw ConnectionNotFoundException()
    }

    @Transactional
    fun delete(tokenId: String) {
        auth.validateSession()
        connectionRepository.delete(get(tokenId = tokenId))
    }
}
