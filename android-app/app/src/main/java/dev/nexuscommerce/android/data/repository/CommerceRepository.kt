package dev.nexuscommerce.android.data.repository

import com.google.gson.JsonParser
import dev.nexuscommerce.android.data.local.TokenManager
import dev.nexuscommerce.android.data.model.*
import dev.nexuscommerce.android.data.remote.NexusApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.util.UUID

class CommerceRepository(
    private val apiService: NexusApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow

    suspend fun getUserName(): String? = tokenManager.getUserName()

    suspend fun getProducts(): List<Product> {
        return apiService.getProducts().items
    }

    suspend fun getCart(): CartResponse {
        return apiService.getCart()
    }

    suspend fun addToCart(productId: String, quantity: Int = 1): CartResponse {
        return apiService.addToCart(AddToCartRequest(productId, quantity))
    }

    suspend fun removeFromCart(productId: String): CartResponse {
        return apiService.removeFromCart(productId)
    }

    suspend fun getOrders(): List<OrderResponse> {
        return apiService.getMyOrders()
    }

    suspend fun checkout(shippingAddress: ShippingAddress): OrderResponse {
        val idempotencyKey = "android-${UUID.randomUUID()}"
        return apiService.checkout(idempotencyKey, CheckoutRequest(shippingAddress))
    }

    suspend fun login(email: String, password: String): AuthResponse {
        val response = apiService.login(LoginRequest(email.trim(), password))
        val name = response.fullName ?: response.email ?: email
        tokenManager.saveAuth(response.accessToken, response.email ?: email, name)
        return response
    }

    suspend fun register(email: String, password: String, fullName: String): AuthResponse {
        val response = apiService.register(RegisterRequest(email.trim(), password, fullName.trim()))
        val name = response.fullName ?: fullName
        tokenManager.saveAuth(response.accessToken, response.email ?: email, name)
        return response
    }

    suspend fun logout() {
        tokenManager.clear()
    }

    fun filterProducts(products: List<Product>, query: String, category: String?): List<Product> {
        return products.filter { product ->
            val matchesCategory = category.isNullOrBlank() ||
                    product.categoryName?.equals(category, ignoreCase = true) == true
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    (product.categoryName?.contains(query, ignoreCase = true) == true)
            matchesCategory && matchesQuery
        }
    }

    fun parseHttpErrorMessage(e: HttpException): String {
        return try {
            val errorJson = e.response()?.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val jsonObj = JsonParser.parseString(errorJson).asJsonObject
                jsonObj.get("message")?.asString
                    ?: jsonObj.get("error")?.asString
                    ?: "Request failed with code ${e.code()}"
            } else {
                "Request failed with code ${e.code()}"
            }
        } catch (_: Exception) {
            "Request failed (${e.code()})"
        }
    }
}
