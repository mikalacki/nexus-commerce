package dev.nexuscommerce.backend.infrastructure.web.dto

import dev.nexuscommerce.backend.domain.model.Cart
import dev.nexuscommerce.backend.domain.model.CartItem
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.util.UUID

data class AddCartItemRequest(
    @field:NotNull val productId: UUID,
    @field:Min(1) @field:Max(99) val quantity: Int = 1
)

data class UpdateCartItemRequest(
    @field:Min(1) @field:Max(99) val quantity: Int
)

data class CartItemResponse(
    val id: UUID,
    val productId: UUID,
    val productName: String,
    val unitPrice: BigDecimal,
    val currency: String,
    val imageUrl: String?,
    val quantity: Int,
    val availableStock: Int,
    val subtotal: BigDecimal
) {
    companion object {
        fun from(item: CartItem) = CartItemResponse(
            id = item.id,
            productId = item.productId,
            productName = item.productName,
            unitPrice = item.unitPrice,
            currency = item.currency,
            imageUrl = item.imageUrl,
            quantity = item.quantity,
            availableStock = item.availableStock,
            subtotal = item.subtotal
        )
    }
}

data class CartResponse(
    val id: UUID,
    val items: List<CartItemResponse>,
    val totalItems: Int,
    val totalAmount: BigDecimal,
    val currency: String
) {
    companion object {
        fun from(cart: Cart) = CartResponse(
            id = cart.id,
            items = cart.items.map { CartItemResponse.from(it) },
            totalItems = cart.totalItems,
            totalAmount = cart.totalAmount,
            currency = cart.currency
        )
    }
}
