package com.revest.pos.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val isTaxable: Boolean,
    val stock: Int
) {
    companion object {
        fun create(
            id: String,
            name: String,
            price: Double,
            isTaxable: Boolean = true,
            stock: Int = 0
        ): Product {
            require(id.isNotBlank()) { "Product ID cannot be blank" }
            require(name.isNotBlank()) { "Product name cannot be blank" }
            require(price >= 0) { "Product price cannot be negative" }
            require(stock >= 0) { "Product stock cannot be negative" }

            return Product(
                id = id,
                name = name,
                price = price,
                isTaxable = isTaxable,
                stock = stock
            )
        }
    }

    fun isInStock(): Boolean = stock > 0

    fun calculateTax(taxRate: Double): Double = if (isTaxable) price * taxRate else 0.0
}