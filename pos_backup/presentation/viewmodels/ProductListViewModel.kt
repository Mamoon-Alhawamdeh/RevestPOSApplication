package com.revest.pos.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revest.pos.domain.usecases.AddToCartUseCase
import com.revest.pos.domain.usecases.GetProductsUseCase
import com.revest.pos.presentation.events.ProductListEvent
import com.revest.pos.presentation.states.ProductListState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class ProductListViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProductListState())
    val state: StateFlow<ProductListState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadProducts()
        observeProducts()
    }

    fun onEvent(event: ProductListEvent) {
        when (event) {
            is ProductListEvent.LoadProducts -> loadProducts()
            is ProductListEvent.RefreshProducts -> refreshProducts()
            is ProductListEvent.SearchProducts -> searchProducts(event.query)
            is ProductListEvent.AddToCart -> addToCart(event.product, event.quantity)
            is ProductListEvent.ClearError -> clearError()
            is ProductListEvent.UpdateProductStock -> updateProductStock(event.productId, event.newStock)
        }
    }

    private fun observeProducts() {
        getProductsUseCase.getProductsFlow()
            .catch { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unknown error occurred"
                )
            }
            .onEach { products ->
                _state.value = _state.value.copy(
                    products = products,
                    isLoading = false,
                    error = null
                )

                // Reapply search filter if there's an active search
                if (_state.value.searchQuery.isNotBlank()) {
                    filterProducts(_state.value.searchQuery)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            getProductsUseCase().fold(
                onSuccess = { products ->
                    _state.value = _state.value.copy(
                        products = products,
                        isLoading = false,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load products"
                    )
                }
            )
        }
    }

    private fun refreshProducts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRefreshing = true, error = null)

            getProductsUseCase.refreshProducts().fold(
                onSuccess = {
                    _state.value = _state.value.copy(
                        isRefreshing = false,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isRefreshing = false,
                        error = exception.message ?: "Failed to refresh products"
                    )
                }
            )
        }
    }

    private fun searchProducts(query: String) {
        searchJob?.cancel()
        _state.value = _state.value.copy(searchQuery = query)

        if (query.isBlank()) {
            _state.value = _state.value.copy(filteredProducts = emptyList())
            return
        }

        searchJob = viewModelScope.launch {
            filterProducts(query)
        }
    }

    private fun filterProducts(query: String) {
        val filtered = _state.value.products.filter { product ->
            product.name.contains(query, ignoreCase = true) ||
            product.id.contains(query, ignoreCase = true)
        }
        _state.value = _state.value.copy(filteredProducts = filtered)
    }

    private fun addToCart(product: com.revest.pos.domain.entities.Product, quantity: Int) {
        viewModelScope.launch {
            addToCartUseCase(product, quantity).fold(
                onSuccess = {
                    // Success feedback could be handled here
                    println("Added ${product.name} to cart (quantity: $quantity)")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to add item to cart"
                    )
                }
            )
        }
    }

    private fun updateProductStock(productId: String, newStock: Int) {
        // This would typically be handled by a separate use case
        // For now, we'll just refresh the products to get updated stock
        refreshProducts()
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}