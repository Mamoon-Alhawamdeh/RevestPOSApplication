package com.revest.pos.domain.entities

import com.benasher44.uuid.uuid4
import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val id: String,
    val product: Product,
    val quantity: Int,
    val addedAt: Long
) {
    companion object {
        fun create(
            product: Product,
            quantity: Int = 1,
            addedAt: Long = System.currentTimeMillis()
        ): CartItem {
            require(quantity > 0) { "Quantity must be greater than 0" }
            require(product.isInStock()) { "Product '${product.name}' is out of stock" }

            return CartItem(
                id = uuid4().toString(),
                product = product,
                quantity = quantity,
                addedAt = addedAt
            )
        }
    }

    fun getSubtotal(): Double = product.price * quantity

    fun getTax(taxRate: Double): Double = product.calculateTax(taxRate) * quantity

    fun withQuantity(newQuantity: Int): CartItem {
        require(newQuantity > 0) { "Quantity must be greater than 0" }
        return copy(quantity = newQuantity)
    }

    fun canIncreaseQuantity(): Boolean = quantity < product.stock
}