package dev.cankolay.unibyte.server.module.connection.controller

import dev.cankolay.unibyte.server.common.dto.ApiResponseDto
import dev.cankolay.unibyte.server.common.web.ApiResponseFactory
import dev.cankolay.unibyte.server.module.connection.dto.ConnectionDto
import dev.cankolay.unibyte.server.module.connection.dto.request.ConnectRequestDto
import dev.cankolay.unibyte.server.module.connection.dto.response.ConnectResponseDto
import dev.cankolay.unibyte.server.module.connection.mapper.toDto
import dev.cankolay.unibyte.server.module.connection.service.ConnectionService
import dev.cankolay.unibyte.server.module.storage.ObjectStorage
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/connection")
class ConnectionController(
    private val responses: ApiResponseFactory,
    private val storage: ObjectStorage,
    private val connectionService: ConnectionService
) {
    @PostMapping("/connect")
    fun connect(@Valid @RequestBody body: ConnectRequestDto): ResponseEntity<ApiResponseDto<ConnectResponseDto>> =
        responses.ok(
            data = ConnectResponseDto(
                token = connectionService.connect(
                    applicationId = body.applicationId,
                    permissions = body.permissions
                )
            )
        )

    @GetMapping("/all")
    fun getAll(): ResponseEntity<ApiResponseDto<List<ConnectionDto>>> =
        responses.ok(data = connectionService.getAll().map { it.toDto(storage = storage) })

    @GetMapping("/{token}")
    fun get(@PathVariable token: String): ResponseEntity<ApiResponseDto<ConnectionDto>> =
        responses.ok(data = connectionService.get(tokenId = token).toDto(storage = storage))

    @DeleteMapping("/{token}")
    fun delete(@PathVariable token: String): ResponseEntity<ApiResponseDto<Nothing>> {
        connectionService.delete(tokenId = token)

        return responses.ok()
    }
}
