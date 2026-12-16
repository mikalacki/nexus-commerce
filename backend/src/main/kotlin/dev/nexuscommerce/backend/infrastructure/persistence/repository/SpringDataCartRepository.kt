package dev.nexuscommerce.backend.infrastructure.persistence.repository

import dev.nexuscommerce.backend.infrastructure.persistence.entity.CartItemJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.CartJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataCartRepository : JpaRepository<CartJpaEntity, UUID> {
    fun findByUserId(userId: UUID): CartJpaEntity?
}

interface SpringDataCartItemRepository : JpaRepository<CartItemJpaEntity, UUID> {
    fun findAllByCartIdOrderByAddedAtAsc(cartId: UUID): List<CartItemJpaEntity>
    fun findByCartIdAndProductId(cartId: UUID, productId: UUID): CartItemJpaEntity?
    fun deleteByCartIdAndProductId(cartId: UUID, productId: UUID)
    fun deleteAllByCartId(cartId: UUID)
}
