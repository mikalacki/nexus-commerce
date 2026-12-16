package dev.nexuscommerce.backend.infrastructure.persistence.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "carts")
class CartJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "user_id", nullable = false, unique = true)
    val userId: UUID,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
)

@Entity
@Table(
    name = "cart_items",
    uniqueConstraints = [UniqueConstraint(name = "uq_cart_product", columnNames = ["cart_id", "product_id"])]
)
class CartItemJpaEntity(
    @Id
    val id: UUID,

    @Column(name = "cart_id", nullable = false)
    val cartId: UUID,

    @Column(name = "product_id", nullable = false)
    val productId: UUID,

    @Column(nullable = false)
    var quantity: Int,

    @Column(name = "added_at", nullable = false)
    val addedAt: Instant
)
