package com.revest.pos.domain.entities

data class CartItem(
    val id: String,
    val product: Product,
    val quantity: Int,
    val addedAt: Long
) {
    val subtotal: Double
        get() = product.price * quantity
}