package dev.nexuscommerce.backend.application.port.outgoing

import dev.nexuscommerce.backend.domain.model.Order
import java.util.UUID

interface OrderRepositoryPort {
    fun findByIdempotencyKey(idempotencyKey: String): Order?
    fun findById(orderId: UUID): Order?
    fun findAllByUserId(userId: UUID): List<Order>
    fun save(order: Order): Order
}
