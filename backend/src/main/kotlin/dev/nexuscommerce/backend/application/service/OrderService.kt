package dev.nexuscommerce.backend.application.service

import dev.nexuscommerce.backend.application.port.incoming.OrderUseCase
import dev.nexuscommerce.backend.application.port.outgoing.CartRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.OrderRepositoryPort
import dev.nexuscommerce.backend.application.port.outgoing.ProductRepositoryPort
import dev.nexuscommerce.backend.domain.exception.EmptyCartException
import dev.nexuscommerce.backend.domain.exception.OutOfStockException
import dev.nexuscommerce.backend.domain.exception.ResourceNotFoundException
import dev.nexuscommerce.backend.domain.exception.UnauthorizedActionException
import dev.nexuscommerce.backend.domain.model.*
import org.springframework.cache.CacheManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.time.Year
import java.util.UUID

@Service
class OrderService(
    private val orderRepository: OrderRepositoryPort,
    private val cartRepository: CartRepositoryPort,
    private val productRepository: ProductRepositoryPort,
    private val cacheManager: CacheManager
) : OrderUseCase {

    @Transactional
    override fun checkout(userId: UUID, idempotencyKey: String, shippingAddress: ShippingAddress): Order {
        val cleanKey = idempotencyKey.trim()

        // 1. Idempotency check: return existing order if this key was already processed
        orderRepository.findByIdempotencyKey(cleanKey)?.let { existingOrder ->
            if (existingOrder.userId != userId) {
                throw UnauthorizedActionException("Idempotency-Key belongs to another user")
            }
            return existingOrder
        }

        // 2. Load and validate user's shopping cart
        val cart = cartRepository.findByUserId(userId)
        if (cart == null || cart.items.isEmpty()) {
            throw EmptyCartException()
        }

        val orderItems = mutableListOf<OrderItem>()
        var totalAmount = BigDecimal.ZERO

        // 3. Validate stock and decrement quantity using JPA @Version optimistic locking
        for (cartItem in cart.items) {
            val product = productRepository.findById(cartItem.productId)
                ?: throw ResourceNotFoundException("Product", cartItem.productId)

            if (!product.isActive || product.stockQuantity < cartItem.quantity) {
                throw OutOfStockException(product.name, cartItem.quantity, product.stockQuantity)
            }

            // Preserving the version field triggers Hibernate's optimistic lock check on flush
            val updatedProduct = product.copy(
                stockQuantity = product.stockQuantity - cartItem.quantity,
                updatedAt = Instant.now()
            )
            productRepository.save(updatedProduct)
            cacheManager.getCache("product_details")?.evict(product.id)

            val subtotal = product.price.multiply(BigDecimal.valueOf(cartItem.quantity.toLong()))
            totalAmount = totalAmount.add(subtotal)

            orderItems.add(
                OrderItem(
                    productId = product.id,
                    productNameSnapshot = product.name,
                    unitPriceSnapshot = product.price,
                    quantity = cartItem.quantity,
                    subtotal = subtotal
                )
            )
        }

        // Evict paginated catalog cache since stock levels changed
        cacheManager.getCache("products_page")?.clear()

        // 4. Persist the order and clear the user's cart
        val order = Order(
            orderNumber = generateOrderNumber(),
            userId = userId,
            idempotencyKey = cleanKey,
            status = OrderStatus.CONFIRMED,
            totalAmount = totalAmount,
            currency = cart.currency,
            shippingAddress = shippingAddress,
            items = orderItems
        )

        val savedOrder = orderRepository.save(order)
        cartRepository.clearItems(cart.id)

        return savedOrder
    }

    @Transactional(readOnly = true)
    override fun getUserOrders(userId: UUID): List<Order> =
        orderRepository.findAllByUserId(userId)

    @Transactional(readOnly = true)
    override fun getOrderById(userId: UUID, orderId: UUID): Order {
        val order = orderRepository.findById(orderId)
            ?: throw ResourceNotFoundException("Order", orderId)
        if (order.userId != userId) {
            throw UnauthorizedActionException("You do not have access to this order")
        }
        return order
    }

    private fun generateOrderNumber(): String {
        val randomSuffix = UUID.randomUUID().toString().substring(0, 8).uppercase()
        return "NX-${Year.now().value}-$randomSuffix"
    }
}
