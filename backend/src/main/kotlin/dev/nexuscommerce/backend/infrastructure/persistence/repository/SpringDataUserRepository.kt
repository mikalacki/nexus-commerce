// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/repository/AuthJpaRepositories.kt
package dev.nexuscommerce.backend.infrastructure.persistence.repository

import dev.nexuscommerce.backend.infrastructure.persistence.entity.RefreshTokenJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.UserJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface SpringDataUserRepository : JpaRepository<UserJpaEntity, UUID> {
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): UserJpaEntity?
}

interface SpringDataRefreshTokenRepository : JpaRepository<RefreshTokenJpaEntity, UUID> {
    fun findByTokenHash(tokenHash: String): RefreshTokenJpaEntity?

    @Modifying
    @Query("UPDATE RefreshTokenJpaEntity r SET r.revoked = true WHERE r.userId = :userId AND r.revoked = false")
    fun revokeAllActiveByUserId(userId: UUID)
}
