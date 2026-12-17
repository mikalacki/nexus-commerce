package dev.nexuscommerce.backend.infrastructure.persistence.adapter

import dev.nexuscommerce.backend.application.port.outgoing.OrderRepositoryPort
import dev.nexuscommerce.backend.domain.model.Order
import dev.nexuscommerce.backend.infrastructure.persistence.entity.OrderItemJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.OrderJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataOrderItemRepository
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataOrderRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class OrderPersistenceAdapter(
    private val orderRepo: SpringDataOrderRepository,
    private val orderItemRepo: SpringDataOrderItemRepository
) : OrderRepositoryPort {

    override fun findByIdempotencyKey(idempotencyKey: String): Order? {
        val entity = orderRepo.findByIdempotencyKey(idempotencyKey) ?: return null
        val items = orderItemRepo.findAllByOrderId(entity.id).map { it.toDomain() }
        return entity.toDomain(items)
    }

    override fun findById(orderId: UUID): Order? {
        val entity = orderRepo.findByIdOrNull(orderId) ?: return null
        val items = orderItemRepo.findAllByOrderId(entity.id).map { it.toDomain() }
        return entity.toDomain(items)
    }

    override fun findAllByUserId(userId: UUID): List<Order> {
        val orders = orderRepo.findAllByUserIdOrderByCreatedAtDesc(userId)
        if (orders.isEmpty()) return emptyList()

        val itemsByOrderId = orderItemRepo.findAllByOrderIdIn(orders.map { it.id })
            .groupBy { it.orderId }

        return orders.map { orderEntity ->
            val domainItems = itemsByOrderId[orderEntity.id].orEmpty().map { it.toDomain() }
            orderEntity.toDomain(domainItems)
        }
    }

    override fun save(order: Order): Order {
        val savedOrder = orderRepo.save(OrderJpaEntity.fromDomain(order))
        val itemEntities = order.items.map { OrderItemJpaEntity.fromDomain(savedOrder.id, it) }
        val savedItems = orderItemRepo.saveAll(itemEntities).map { it.toDomain() }
        return savedOrder.toDomain(savedItems)
    }
}
