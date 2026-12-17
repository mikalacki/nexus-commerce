package dev.nexuscommerce.android.data.model

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val stockQuantity: Int,
    val categoryName: String? = null
)

data class ProductPageResponse(
    val items: List<Product> = emptyList(),
    val totalElements: Int = 0,
    val totalPages: Int = 0,
    val page: Int = 0
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String
)

data class AuthResponse(
    val accessToken: String,
    val email: String? = null,
    val fullName: String? = null
)

data class CartItem(
    val productId: String,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int,
    val subtotal: Double
)

data class CartResponse(
    val items: List<CartItem> = emptyList(),
    val totalItems: Int = 0,
    val totalAmount: Double = 0.0
)

data class AddToCartRequest(
    val productId: String,
    val quantity: Int = 1
)

data class ShippingAddress(
    val fullName: String,
    val street: String,
    val city: String,
    val postalCode: String,
    val country: String = "RS",
    val phone: String
)

data class CheckoutRequest(
    val shippingAddress: ShippingAddress
)

data class OrderResponse(
    val orderNumber: String,
    val status: String,
    val totalAmount: Double? = null,
    val createdAt: String? = null
)
