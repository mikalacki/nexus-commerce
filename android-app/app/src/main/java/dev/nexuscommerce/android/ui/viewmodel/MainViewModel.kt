package dev.nexuscommerce.android.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.nexuscommerce.android.data.model.ShippingAddress
import dev.nexuscommerce.android.data.repository.CommerceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainViewModel(
    private val repository: CommerceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        observeAuthState()
        loadProducts()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            repository.tokenFlow.collect { token ->
                val isAuth = !token.isNullOrBlank()
                val name = if (isAuth) repository.getUserName() else null
                _uiState.update { it.copy(isAuthenticated = isAuth, userName = name) }
                if (isAuth) {
                    loadCart()
                    loadOrders()
                } else {
                    _uiState.update { it.copy(cart = null, orders = emptyList()) }
                }
            }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val products = repository.getProducts()
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        products = products,
                        filteredProducts = repository.filterProducts(products, state.searchQuery, state.selectedCategory)
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to load products: ${e.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun loadCart() {
        if (!_uiState.value.isAuthenticated) return
        viewModelScope.launch {
            try {
                val cartResponse = repository.getCart()
                _uiState.update { it.copy(cart = cartResponse) }
            } catch (e: Exception) {
                if (e is HttpException && e.code() == 401) {
                    _uiState.update { it.copy(cart = null) }
                }
            }
        }
    }

    fun loadOrders() {
        if (!_uiState.value.isAuthenticated) return
        viewModelScope.launch {
            try {
                val ordersList = repository.getOrders()
                _uiState.update { it.copy(orders = ordersList) }
            } catch (_: Exception) {
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredProducts = repository.filterProducts(state.products, query, state.selectedCategory)
            )
        }
    }

    fun selectCategory(category: String?) {
        val selected = if (category == "All") null else category
        _uiState.update { state ->
            state.copy(
                selectedCategory = selected,
                filteredProducts = repository.filterProducts(state.products, state.searchQuery, selected)
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = repository.login(email, password)
                val name = response.fullName ?: response.email ?: email
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showAuthDialog = false,
                        successMessage = "Welcome back, $name!"
                    )
                }
                loadCart()
                loadOrders()
            } catch (e: HttpException) {
                val msg = repository.parseHttpErrorMessage(e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Login failed: $msg") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Login failed: ${e.localizedMessage}") }
            }
        }
    }

    fun register(email: String, password: String, fullName: String) {
        if (email.isBlank() || password.isBlank() || fullName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all fields.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = repository.register(email, password, fullName)
                val name = response.fullName ?: fullName
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showAuthDialog = false,
                        successMessage = "Account created! Welcome, $name!"
                    )
                }
                loadCart()
                loadOrders()
            } catch (e: HttpException) {
                val msg = repository.parseHttpErrorMessage(e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Registration failed: $msg") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Registration failed: ${e.localizedMessage}") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    isAuthenticated = false,
                    userName = null,
                    cart = null,
                    orders = emptyList(),
                    successMessage = "Logged out successfully"
                )
            }
        }
    }

    fun addToCart(productId: String, quantity: Int = 1) {
        if (!_uiState.value.isAuthenticated) {
            openAuthDialog()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val updatedCart = repository.addToCart(productId, quantity)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        cart = updatedCart,
                        successMessage = "Item added to cart"
                    )
                }
            } catch (e: HttpException) {
                val msg = repository.parseHttpErrorMessage(e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Could not add item to cart: $msg") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun removeFromCart(productId: String) {
        if (!_uiState.value.isAuthenticated) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val updatedCart = repository.removeFromCart(productId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        cart = updatedCart,
                        successMessage = "Item removed from cart"
                    )
                }
            } catch (e: HttpException) {
                val msg = repository.parseHttpErrorMessage(e)
                _uiState.update { it.copy(isLoading = false, errorMessage = "Could not remove item: $msg") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun checkout(shippingAddress: ShippingAddress) {
        if (!_uiState.value.isAuthenticated) {
            openAuthDialog()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val order = repository.checkout(shippingAddress)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastConfirmedOrder = order,
                        successMessage = "Order placed successfully!"
                    )
                }
                loadCart()
                loadProducts()
                loadOrders()
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Stock was updated by another transaction. Please review your cart and try again."
                        )
                    }
                } else {
                    val msg = repository.parseHttpErrorMessage(e)
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Checkout failed: $msg") }
                }
                loadCart()
                loadProducts()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Checkout failed: ${e.localizedMessage}") }
                loadCart()
                loadProducts()
            }
        }
    }

    fun openAuthDialog(tab: Int = 0) {
        _uiState.update { it.copy(showAuthDialog = true, authTab = tab, errorMessage = null) }
    }

    fun setAuthTab(tab: Int) {
        _uiState.update { it.copy(authTab = tab, errorMessage = null) }
    }

    fun dismissAuthDialog() {
        _uiState.update { it.copy(showAuthDialog = false, errorMessage = null) }
    }

    fun openCartSheet() {
        _uiState.update { it.copy(showCartSheet = true, errorMessage = null) }
    }

    fun dismissCartSheet() {
        _uiState.update { it.copy(showCartSheet = false, errorMessage = null) }
    }

    fun openOrdersSheet() {
        if (!_uiState.value.isAuthenticated) {
            openAuthDialog()
            return
        }
        loadOrders()
        _uiState.update { it.copy(showOrdersSheet = true, errorMessage = null) }
    }

    fun dismissOrdersSheet() {
        _uiState.update { it.copy(showOrdersSheet = false) }
    }

    fun dismissConfirmedOrder() {
        _uiState.update { it.copy(lastConfirmedOrder = null, showCartSheet = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }
}

