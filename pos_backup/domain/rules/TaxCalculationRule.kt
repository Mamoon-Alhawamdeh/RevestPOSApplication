package com.revest.pos.domain.rules

import com.revest.pos.domain.entities.CartItem

object TaxCalculationRule {
    const val TAX_RATE = 0.10 // 10% tax rate

    fun calculateTax(cartItems: List<CartItem>): Double {
        return cartItems.sumOf { cartItem ->
            if (cartItem.product.isTaxable) {
                cartItem.product.price * cartItem.quantity * TAX_RATE
            } else {
                0.0
            }
        }
    }

    fun calculateTaxForItem(cartItem: CartItem): Double {
        return if (cartItem.product.isTaxable) {
            cartItem.product.price * cartItem.quantity * TAX_RATE
        } else {
            0.0
        }
    }
}