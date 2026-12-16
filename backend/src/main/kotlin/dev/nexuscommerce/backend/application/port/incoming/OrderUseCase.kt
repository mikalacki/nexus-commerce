package dev.nexuscommerce.backend.application.port.incoming

import dev.nexuscommerce.backend.domain.model.Order
import dev.nexuscommerce.backend.domain.model.ShippingAddress
import java.util.UUID

interface OrderUseCase {
    fun checkout(userId: UUID, idempotencyKey: String, shippingAddress: ShippingAddress): Order
    fun getUserOrders(userId: UUID): List<Order>
    fun getOrderById(userId: UUID, orderId: UUID): Order
}
