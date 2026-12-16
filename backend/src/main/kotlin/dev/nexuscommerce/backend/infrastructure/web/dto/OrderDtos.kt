package dev.nexuscommerce.backend.infrastructure.web.dto

import dev.nexuscommerce.backend.domain.model.Order
import dev.nexuscommerce.backend.domain.model.OrderItem
import dev.nexuscommerce.backend.domain.model.ShippingAddress
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class ShippingAddressDto(
    @field:NotBlank val fullName: String,
    @field:NotBlank val street: String,
    @field:NotBlank val city: String,
    @field:NotBlank val postalCode: String,
    @field:NotBlank val country: String,
    @field:NotBlank val phone: String
) {
    fun toDomain() = ShippingAddress(fullName, street, city, postalCode, country, phone)

    companion object {
        fun from(a: ShippingAddress) = ShippingAddressDto(
            a.fullName, a.street, a.city, a.postalCode, a.country, a.phone
        )
    }
}

data class CheckoutRequest(
    @field:NotNull
    @field:Valid
    val shippingAddress: ShippingAddressDto
)

data class OrderItemResponse(
    val id: UUID,
    val productId: UUID,
    val productName: String,
    val unitPrice: BigDecimal,
    val quantity: Int,
    val subtotal: BigDecimal
) {
    companion object {
        fun from(item: OrderItem) = OrderItemResponse(
            item.id, item.productId, item.productNameSnapshot,
            item.unitPriceSnapshot, item.quantity, item.subtotal
        )
    }
}

data class OrderResponse(
    val id: UUID,
    val orderNumber: String,
    val status: String,
    val totalAmount: BigDecimal,
    val currency: String,
    val shippingAddress: ShippingAddressDto,
    val items: List<OrderItemResponse>,
    val createdAt: Instant
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = order.id,
            orderNumber = order.orderNumber,
            status = order.status.name,
            totalAmount = order.totalAmount,
            currency = order.currency,
            shippingAddress = ShippingAddressDto.from(order.shippingAddress),
            items = order.items.map { OrderItemResponse.from(it) },
            createdAt = order.createdAt
        )
    }
}
