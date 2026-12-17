package dev.nexuscommerce.backend.infrastructure.persistence.adapter

import dev.nexuscommerce.backend.application.port.outgoing.CartRepositoryPort
import dev.nexuscommerce.backend.domain.model.Cart
import dev.nexuscommerce.backend.domain.model.CartItem
import dev.nexuscommerce.backend.infrastructure.persistence.entity.CartItemJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.entity.CartJpaEntity
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataCartItemRepository
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataCartRepository
import dev.nexuscommerce.backend.infrastructure.persistence.repository.SpringDataProductRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class CartPersistenceAdapter(
    private val cartRepo: SpringDataCartRepository,
    private val itemRepo: SpringDataCartItemRepository,
    private val productRepo: SpringDataProductRepository
) : CartRepositoryPort {

    override fun findByUserId(userId: UUID): Cart? {
        val cartEntity = cartRepo.findByUserId(userId) ?: return null
        val rawItems = itemRepo.findAllByCartIdOrderByAddedAtAsc(cartEntity.id)
        val productsById = productRepo.findAllById(rawItems.map { it.productId }).associateBy { it.id }

        val domainItems = rawItems.mapNotNull { item ->
            val product = productsById[item.productId] ?: return@mapNotNull null
            CartItem(
                id = item.id,
                productId = product.id,
                productName = product.name,
                unitPrice = product.price,
                currency = product.currency,
                imageUrl = product.imageUrl,
                quantity = item.quantity,
                availableStock = product.stockQuantity,
                addedAt = item.addedAt
            )
        }

        return Cart(
            id = cartEntity.id,
            userId = cartEntity.userId,
            items = domainItems,
            updatedAt = cartEntity.updatedAt
        )
    }

    override fun createForUser(userId: UUID): Cart {
        val now = Instant.now()
        val saved = cartRepo.save(CartJpaEntity(id = UUID.randomUUID(), userId = userId, updatedAt = now))
        return Cart(id = saved.id, userId = saved.userId, items = emptyList(), updatedAt = saved.updatedAt)
    }

    override fun upsertItem(cartId: UUID, productId: UUID, quantity: Int) {
        val existing = itemRepo.findByCartIdAndProductId(cartId, productId)
        if (existing != null) {
            existing.quantity = quantity
            itemRepo.save(existing)
        } else {
            itemRepo.save(
                CartItemJpaEntity(
                    id = UUID.randomUUID(),
                    cartId = cartId,
                    productId = productId,
                    quantity = quantity,
                    addedAt = Instant.now()
                )
            )
        }
        touchCart(cartId)
    }

    override fun removeItem(cartId: UUID, productId: UUID) {
        itemRepo.deleteByCartIdAndProductId(cartId, productId)
        touchCart(cartId)
    }

    override fun clearItems(cartId: UUID) {
        itemRepo.deleteAllByCartId(cartId)
        touchCart(cartId)
    }

    private fun touchCart(cartId: UUID) {
        cartRepo.findByIdOrNull(cartId)?.let {
            it.updatedAt = Instant.now()
            cartRepo.save(it)
        }
    }
}
