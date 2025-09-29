package com.revest.pos.presentation.events

import com.revest.pos.domain.entities.Product

sealed class CartEvent {
    data object LoadCart : CartEvent()
    data class AddItem(val product: Product, val quantity: Int = 1) : CartEvent()
    data class RemoveItem(val productId: String) : CartEvent()
    data class UpdateQuantity(val productId: String, val quantity: Int) : CartEvent()
    data class IncreaseQuantity(val productId: String) : CartEvent()
    data class DecreaseQuantity(val productId: String) : CartEvent()
    data object ClearCart : CartEvent()
    data object Checkout : CartEvent()
    data object ClearError : CartEvent()
    data object ClearCheckoutSuccess : CartEvent()
}