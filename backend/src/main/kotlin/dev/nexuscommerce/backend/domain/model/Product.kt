// backend/src/main/kotlin/dev/nexuscommerce/backend/domain/model/Product.kt
package dev.nexuscommerce.backend.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class Product(
    val id: UUID = UUID.randomUUID(),
    val categoryId: UUID,
    val sku: String,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val currency: String = "EUR",
    val stockQuantity: Int,
    val imageUrl: String?,
    val isActive: Boolean = true,
    val version: Long = 0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
