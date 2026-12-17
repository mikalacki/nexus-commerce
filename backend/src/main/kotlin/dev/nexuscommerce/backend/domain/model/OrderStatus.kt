package dev.nexuscommerce.backend.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
}

data class ShippingAddress(
    val fullName: String,
    val street: String,
    val city: String,
    val postalCode: String,
    val country: String,
    val phone: String
)

data class OrderItem(
    val id: UUID = UUID.randomUUID(),
    val productId: UUID,
    val productNameSnapshot: String,
    val unitPriceSnapshot: BigDecimal,
    val quantity: Int,
    val subtotal: BigDecimal
)

data class Order(
    val id: UUID = UUID.randomUUID(),
    val orderNumber: String,
    val userId: UUID,
    val idempotencyKey: String,
    val status: OrderStatus = OrderStatus.CONFIRMED,
    val totalAmount: BigDecimal,
    val currency: String = "EUR",
    val shippingAddress: ShippingAddress,
    val items: List<OrderItem>,
    val version: Long = 0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
