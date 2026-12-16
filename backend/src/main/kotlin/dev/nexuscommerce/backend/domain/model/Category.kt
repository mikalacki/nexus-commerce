// backend/src/main/kotlin/dev/nexuscommerce/backend/domain/model/Category.kt
package dev.nexuscommerce.backend.domain.model

import java.time.Instant
import java.util.UUID

data class Category(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val slug: String,
    val description: String?,
    val createdAt: Instant = Instant.now()
)
