package dev.nexuscommerce.backend.application.service

import dev.nexuscommerce.backend.application.port.incoming.CartUseCase
import dev.nexuscommerce.backend.application.port.outgoing.CartRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.ProductRepositoryPort
import dev.nexuscommerce.backend.domain.exception.OutOfStockException
import dev.nexuscommerce.backend.domain.exception.ResourceNotFoundException
import dev.nexuscommerce.backend.domain.model.Cart
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CartService(
    private val cartRepository: CartRepositoryPort,
    private val productRepository: ProductRepositoryPort
) : CartUseCase {

    @Transactional
    override fun getCart(userId: UUID): Cart =
        cartRepository.findByUserId(userId) ?: cartRepository.createForUser(userId)

    @Transactional
    override fun addItem(userId: UUID, productId: UUID, quantity: Int): Cart {
        val product = productRepository.findById(productId)
            ?: throw ResourceNotFoundException("Product", productId)

        if (!product.isActive) {
            throw ResourceNotFoundException("Product", productId)
        }

        val cart = getCart(userId)
        val existingQuantity = cart.items.find { it.productId == productId }?.quantity ?: 0
        val newQuantity = existingQuantity + quantity

        if (newQuantity > product.stockQuantity) {
            throw OutOfStockException(product.name, newQuantity, product.stockQuantity)
        }

        cartRepository.upsertItem(cart.id, productId, newQuantity)
        return getCart(userId)
    }

    @Transactional
    override fun updateItemQuantity(userId: UUID, productId: UUID, quantity: Int): Cart {
        val cart = getCart(userId)
        if (cart.items.none { it.productId == productId }) {
            throw ResourceNotFoundException("CartItem", productId)
        }

        val product = productRepository.findById(productId)
            ?: throw ResourceNotFoundException("Product", productId)

        if (quantity > product.stockQuantity) {
            throw OutOfStockException(product.name, quantity, product.stockQuantity)
        }

        cartRepository.upsertItem(cart.id, productId, quantity)
        return getCart(userId)
    }

    @Transactional
    override fun removeItem(userId: UUID, productId: UUID): Cart {
        val cart = getCart(userId)
        cartRepository.removeItem(cart.id, productId)
        return getCart(userId)
    }

    @Transactional
    override fun clearCart(userId: UUID) {
        val cart = cartRepository.findByUserId(userId) ?: return
        cartRepository.clearItems(cart.id)
    }
}
