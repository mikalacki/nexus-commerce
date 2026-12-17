package dev.nexuscommerce.backend.application.port.incoming

import dev.nexuscommerce.backend.domain.model.Cart
import java.util.UUID

interface CartUseCase {
    fun getCart(userId: UUID): Cart
    fun addItem(userId: UUID, productId: UUID, quantity: Int): Cart
    fun updateItemQuantity(userId: UUID, productId: UUID, quantity: Int): Cart
    fun removeItem(userId: UUID, productId: UUID): Cart
    fun clearCart(userId: UUID)
}
