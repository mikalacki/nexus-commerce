package dev.nexuscommerce.backend.infrastructure.web.controller

import dev.nexuscommerce.backend.application.port.incoming.CartUseCase
import dev.nexuscommerce.backend.infrastructure.config.AuthenticatedUser
import dev.nexuscommerce.backend.infrastructure.web.dto.AddCartItemRequest
import dev.nexuscommerce.backend.infrastructure.web.dto.CartResponse
import dev.nexuscommerce.backend.infrastructure.web.dto.UpdateCartItemRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/cart")
class CartController(
    private val cartUseCase: CartUseCase
) {

    @GetMapping
    fun getCart(@AuthenticationPrincipal user: AuthenticatedUser): CartResponse =
        CartResponse.from(cartUseCase.getCart(user.userId))

    @PostMapping("/items")
    fun addItem(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @Valid @RequestBody request: AddCartItemRequest
    ): CartResponse =
        CartResponse.from(cartUseCase.addItem(user.userId, request.productId, request.quantity))

    @PutMapping("/items/{productId}")
    fun updateItemQuantity(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable productId: UUID,
        @Valid @RequestBody request: UpdateCartItemRequest
    ): CartResponse =
        CartResponse.from(cartUseCase.updateItemQuantity(user.userId, productId, request.quantity))

    @DeleteMapping("/items/{productId}")
    fun removeItem(
        @AuthenticationPrincipal user: AuthenticatedUser,
        @PathVariable productId: UUID
    ): CartResponse =
        CartResponse.from(cartUseCase.removeItem(user.userId, productId))

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun clearCart(@AuthenticationPrincipal user: AuthenticatedUser) =
        cartUseCase.clearCart(user.userId)
}
