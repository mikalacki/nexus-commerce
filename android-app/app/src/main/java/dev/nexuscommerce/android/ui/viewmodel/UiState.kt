package dev.nexuscommerce.android.ui.viewmodel

import dev.nexuscommerce.android.data.model.CartResponse
import dev.nexuscommerce.android.data.model.OrderResponse
import dev.nexuscommerce.android.data.model.Product

data class UiState(
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val cart: CartResponse? = null,
    val orders: List<OrderResponse> = emptyList(),
    val isAuthenticated: Boolean = false,
    val userName: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val lastConfirmedOrder: OrderResponse? = null,
    val showAuthDialog: Boolean = false,
    val showCartSheet: Boolean = false,
    val showOrdersSheet: Boolean = false,
    val authTab: Int = 0
)
