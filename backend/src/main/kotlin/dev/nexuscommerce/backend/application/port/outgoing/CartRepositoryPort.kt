package dev.nexuscommerce.backend.application.port.outgoing

import dev.nexuscommerce.backend.domain.model.Cart
import java.util.UUID

interface CartRepositoryPort {
    fun findByUserId(userId: UUID): Cart?
    fun createForUser(userId: UUID): Cart
    fun upsertItem(cartId: UUID, productId: UUID, quantity: Int)
    fun removeItem(cartId: UUID, productId: UUID)
    fun clearItems(cartId: UUID)
}
