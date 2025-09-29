package com.revest.pos.presentation.states

import com.revest.pos.domain.entities.Product

data class ProductListState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val filteredProducts: List<Product> = emptyList()
) {
    val isEmpty: Boolean
        get() = products.isEmpty() && !isLoading

    val hasError: Boolean
        get() = error != null

    val displayProducts: List<Product>
        get() = if (searchQuery.isBlank()) products else filteredProducts
}