package dev.nexuscommerce.backend.infrastructure.web.controller

import dev.nexuscommerce.backend.application.port.incoming.OrderUseCase
import dev.nexuscommerce.backend.infrastructure.config.AuthenticatedUser
import dev.nexuscommerce.backend.infrastructure.web.dto.CheckoutRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.OrderResponse
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/orders")
@Validated
class OrderController(
    private val orderUseCase: OrderUseCase
) {

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    fun checkout(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @RequestHeader("Idempotency-Key") @NotBlank idempotencyKey: String,
        @Valid @RequestBody request: CheckoutRequest
    ): OrderResponse {
        val order = orderUseCase.checkout(user.userId, idempotencyKey, request.shippingAddress.toDomain())
        return OrderResponse.from(order)
    }

    @GetMapping
    fun getMyOrders(@AuthenticationPrincipal user: AuthenticatedUser): List<OrderResponse> =
        orderUseCase.getUserOrders(user.userId).map { OrderResponse.from(it) }

    @GetMapping("/{id}")
    fun getOrderById(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable id: UUID
    ): OrderResponse =
        OrderResponse.from(orderUseCase.getOrderById(user.userId, id))
}
