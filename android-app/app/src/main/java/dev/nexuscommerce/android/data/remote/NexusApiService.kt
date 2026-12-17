package dev.nexuscommerce.android.data.remote

import dev.nexuscommerce.android.data.model.*
import retrofit2.http.*

interface NexusApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): ProductPageResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("cart")
    suspend fun getCart(): CartResponse

    @POST("cart/items")
    suspend fun addToCart(@Body request: AddToCartRequest): CartResponse

    @DELETE("cart/items/{productId}")
    suspend fun removeFromCart(@Path("productId") productId: String): CartResponse

    @POST("orders/checkout")
    suspend fun checkout(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CheckoutRequest
    ): OrderResponse

    @GET("orders")
    suspend fun getMyOrders(): List<OrderResponse>
}
