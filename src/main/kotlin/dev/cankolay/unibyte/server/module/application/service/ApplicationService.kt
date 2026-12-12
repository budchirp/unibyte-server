package dev.cankolay.unibyte.server.module.application.service

import dev.cankolay.unibyte.server.module.application.entity.Application
import dev.cankolay.unibyte.server.module.application.exception.ApplicationNotFoundException
import dev.cankolay.unibyte.server.module.application.exception.DeveloperProgramRequiredException
import dev.cankolay.unibyte.server.module.application.repository.ApplicationRepository
import dev.cankolay.unibyte.server.module.auth.service.AuthService
import dev.cankolay.unibyte.server.module.connection.repository.ConnectionRepository
import dev.cankolay.unibyte.server.module.storage.image.entity.ImageTarget
import dev.cankolay.unibyte.server.module.storage.image.service.ImageService
import dev.cankolay.unibyte.server.module.storage.image.service.ImageTargets
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ApplicationService(
    private val applicationRepository: ApplicationRepository,
    private val connectionRepository: ConnectionRepository,
    private val auth: AuthService,
    private val images: ImageService,
    private val imageTargets: ImageTargets
) {
    @Transactional
    fun create(name: String, description: String): Application {
        auth.validateSession()

        val user = auth.user()
        if (!user.profile.dev) {
            throw DeveloperProgramRequiredException()
        }

        return applicationRepository.save(
            Application(
                name = name,
                description = description,
                owner = user
            )
        )
    }

    @Transactional
    fun update(id: String, name: String, description: String): Application {
        auth.validateSession()

        val application = getOwned(id = id)

        application.name = name
        application.description = description

        return application
    }

    @Transactional(readOnly = true)
    fun getAll(): List<Application> {
        auth.validateSession()

        return applicationRepository.findAllByOwnerId(ownerId = auth.id())
    }

    @Transactional(readOnly = true)
    fun get(id: String): Application =
        applicationRepository.findById(id).orElseThrow { ApplicationNotFoundException() }

    @Transactional(readOnly = true)
    fun getOwned(id: String): Application =
        applicationRepository.findByIdAndOwnerId(id = id, ownerId = auth.id())
            ?: throw ApplicationNotFoundException()

    @Transactional
    fun delete(id: String) {
        auth.validateSession()

        imageTargets.lock(
            ownerId = auth.id(),
            target = ImageTarget.APPLICATION_ICON,
            targetId = id
        )
        val application = getOwned(id = id)
        connectionRepository.deleteAll(connectionRepository.findAllByApplicationId(applicationId = id))
        images.remove(
            ownerId = auth.id(),
            target = ImageTarget.APPLICATION_ICON,
            targetId = id
        )
        applicationRepository.delete(application)
    }
}
