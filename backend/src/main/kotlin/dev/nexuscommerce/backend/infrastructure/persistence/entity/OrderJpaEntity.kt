package dev.nexuscommerce.backend.infrastructure.persistence.entity

import dev.nexuscommerce.backend.domain.model.*
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "orders")
class OrderJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "order_number", nullable = false, unique = true)
    val orderNumber: String,

    @Column(name = "user_id", nullable = false)
    val userId: UUID,

    @Column(name = "idempotency_key", nullable = false, unique = true)
    val idempotencyKey: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OrderStatus,

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    val totalAmount: BigDecimal,

    @Column(nullable = false, length = 3)
    val currency: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "shipping_address", nullable = false, columnDefinition = "jsonb")
    val shippingAddress: ShippingAddress,

    @Version
    @Column(nullable = false)
    var version: Long = 0,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
) {
    fun toDomain(items: List<OrderItem>) = Order(
        id, orderNumber, userId, idempotencyKey, status,
        totalAmount, currency, shippingAddress, items, version, createdAt, updatedAt
    )

    companion object {
        fun fromDomain(o: Order) = OrderJpaEntity(
            o.id, o.orderNumber, o.userId, o.idempotencyKey, o.status,
            o.totalAmount, o.currency, o.shippingAddress, o.version, o.createdAt, o.updatedAt
        )
    }
}

@Entity
@Table(name = "order_items")
class OrderItemJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "order_id", nullable = false)
    val orderId: UUID,

    @Column(name = "product_id", nullable = false)
    val productId: UUID,

    @Column(name = "product_name_snapshot", nullable = false)
    val productNameSnapshot: String,

    @Column(name = "unit_price_snapshot", nullable = false, precision = 12, scale = 2)
    val unitPriceSnapshot: BigDecimal,

    @Column(nullable = false)
    val quantity: Int,

    @Column(nullable = false, precision = 12, scale = 2)
    val subtotal: BigDecimal
) {
    fun toDomain() = OrderItem(
        id, productId, productNameSnapshot, unitPriceSnapshot, quantity, subtotal
    )

    companion object {
        fun fromDomain(orderId: UUID, item: OrderItem) = OrderItemJpaEntity(
            item.id, orderId, item.productId, item.productNameSnapshot,
            item.unitPriceSnapshot, item.quantity, item.subtotal
        )
    }
}
