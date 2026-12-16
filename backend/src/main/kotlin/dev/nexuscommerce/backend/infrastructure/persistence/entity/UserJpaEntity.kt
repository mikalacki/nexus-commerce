// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/persistence/entity/UserJpaEntity.kt
package dev.nexuscommerce.backend.infrastructure.persistence.entity

import dev.nexuscommerce.backend.domain.model.Role
import dev.nexuscommerce.backend.domain.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    val id: UUID,

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(name = "password_hash", nullable = false)
    val passwordHash: String,

    @Column(name = "full_name", nullable = false)
    val fullName: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val role: Role,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
) {
    fun toDomain() = User(id, email, passwordHash, fullName, role, createdAt, updatedAt)

    companion object {
        fun fromDomain(user: User) = UserJpaEntity(
            user.id, user.email, user.passwordHash, user.fullName, user.role, user.createdAt, user.updatedAt
        )
    }
}
