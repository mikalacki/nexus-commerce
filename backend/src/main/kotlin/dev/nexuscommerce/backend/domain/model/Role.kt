// backend/src/main/kotlin/dev/nexuscommerce/backend/domain/model/User.kt
package dev.nexuscommerce.backend.domain.model

import java.time.Instant
import java.util.UUID

enum class Role {
    CUSTOMER, ADMIN
}

data class User(
    val id: UUID = UUID.randomUUID(),
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val role: Role = Role.CUSTOMER,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
