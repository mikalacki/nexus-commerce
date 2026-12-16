// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/entity/RefreshTokenJpaEntity.kt
package dev.nexuscommerce.backend.infrastructure.persistence.entity

import dev.nexuscommerce.backend.domain.model.RefreshToken
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "refresh_tokens")
class RefreshTokenJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "user_id", nullable = false)
    val userId: UUID,

    @Column(name = "token_hash", nullable = false, unique = true)
    val tokenHash: String,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: Instant,

    @Column(nullable = false)
    var revoked: Boolean,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant
) {
    fun toDomain() = RefreshToken(id, userId, tokenHash, expiresAt, revoked, createdAt)

    companion object {
        fun fromDomain(token: RefreshToken) = RefreshTokenJpaEntity(
            token.id, token.userId, token.tokenHash, token.expiresAt, token.revoked, token.createdAt
        )
    }
}
