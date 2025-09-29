package com.revest.pos.domain.rules

import com.revest.pos.domain.entities.CartItem

data class CartTotals(
    val subtotal: Double,
    val tax: Double,
    val discount: Double,
    val total: Double
)

object CartCalculator {

    fun calculateTotals(cartItems: List<CartItem>): CartTotals {
        val subtotal = calculateSubtotal(cartItems)
        val tax = TaxCalculationRule.calculateTax(cartItems)
        val discount = DiscountRule.calculateDiscount(subtotal)
        val total = subtotal + tax - discount

        return CartTotals(
            subtotal = subtotal,
            tax = tax,
            discount = discount,
            total = total
        )
    }

    fun calculateSubtotal(cartItems: List<CartItem>): Double {
        return cartItems.sumOf { it.getSubtotal() }
    }

    fun calculateTotalItemCount(cartItems: List<CartItem>): Int {
        return cartItems.sumOf { it.quantity }
    }

    fun isCartEmpty(cartItems: List<CartItem>): Boolean {
        return cartItems.isEmpty()
    }

    fun formatPrice(price: Double): String {
        return String.format("%.2f", price)
    }
}