// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/adapter/AuthPersistenceAdapter.kt
package dev.nexuscommerce.backend.infrastructure.persistence.adapter

import dev.nexuscommerce.backend.application.port.outgoing.RefreshTokenRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.UserRepositoryPort
import dev.nexuscommerce.backend.domain.model.RefreshToken
import dev.nexuscommerce.backend.domain.model.User
import dev.nexuscommerce.backend.infrastructure.persistence.entity.RefreshTokenJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.UserJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataRefreshTokenRepository
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataUserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class AuthPersistenceAdapter(
    private val userRepo: SpringDataUserRepository,
    private val tokenRepo: SpringDataRefreshTokenRepository
) : UserRepositoryPort, RefreshTokenRepositoryPort {

    override fun existsByEmail(email: String): Boolean = userRepo.existsByEmail(email)
    override fun findByEmail(email: String): User? = userRepo.findByEmail(email)?.toDomain()
    override fun findById(id: UUID): User? = userRepo.findByIdOrNull(id)?.toDomain()
    override fun save(user: User): User = userRepo.save(UserJpaEntity.fromDomain(user)).toDomain()

    override fun save(refreshToken: RefreshToken): RefreshToken =
        tokenRepo.save(RefreshTokenJpaEntity.fromDomain(refreshToken)).toDomain()

    override fun findByTokenHash(tokenHash: String): RefreshToken? =
        tokenRepo.findByTokenHash(tokenHash)?.toDomain()

    override fun revokeAllForUser(userId: UUID) = tokenRepo.revokeAllActiveByUserId(userId)
}
