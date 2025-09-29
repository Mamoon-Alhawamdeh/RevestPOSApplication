package com.revest.pos.presentation.events

import com.revest.pos.domain.entities.Product

sealed class ProductListEvent {
    data object LoadProducts : ProductListEvent()
    data object RefreshProducts : ProductListEvent()
    data class SearchProducts(val query: String) : ProductListEvent()
    data class AddToCart(val product: Product, val quantity: Int = 1) : ProductListEvent()
    data object ClearError : ProductListEvent()
    data class UpdateProductStock(val productId: String, val newStock: Int) : ProductListEvent()
}