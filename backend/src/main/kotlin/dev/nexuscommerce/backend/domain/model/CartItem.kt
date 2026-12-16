package dev.nexuscommerce.backend.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class CartItem(
    val id: UUID = UUID.randomUUID(),
    val productId: UUID,
    val productName: String,
    val unitPrice: BigDecimal,
    val currency: String,
    val imageUrl: String?,
    val quantity: Int,
    val availableStock: Int,
    val addedAt: Instant = Instant.now()
) {
    val subtotal: BigDecimal
        get() = unitPrice.multiply(BigDecimal.valueOf(quantity.toLong()))
}

data class Cart(
    val id: UUID = UUID.randomUUID(),
    val userId: UUID,
    val items: List<CartItem> = emptyList(),
    val updatedAt: Instant = Instant.now()
) {
    val totalItems: Int
        get() = items.sumOf { it.quantity }

    val totalAmount: BigDecimal
        get() = items.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.subtotal) }

    val currency: String
        get() = items.firstOrNull()?.currency ?: "EUR"
}
