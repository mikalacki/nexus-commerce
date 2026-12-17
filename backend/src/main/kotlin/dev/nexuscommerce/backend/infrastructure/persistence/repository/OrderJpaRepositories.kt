package dev.nexuscommerce.backend.infrastructure.persistence.repository

import dev.nexuscommerce.backend.infrastructure.persistence.entity.OrderItemJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.OrderJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataOrderRepository : JpaRepository<OrderJpaEntity, UUID> {
    fun findByIdempotencyKey(idempotencyKey: String): OrderJpaEntity?
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<OrderJpaEntity>
}

interface SpringDataOrderItemRepository : JpaRepository<OrderItemJpaEntity, UUID> {
    fun findAllByOrderId(orderId: UUID): List<OrderItemJpaEntity>
    fun findAllByOrderIdIn(orderIds: List<UUID>): List<OrderItemJpaEntity>
}
