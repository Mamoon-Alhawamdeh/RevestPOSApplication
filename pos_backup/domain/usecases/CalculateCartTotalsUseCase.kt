package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.rules.CartCalculator
import com.revest.pos.domain.rules.CartTotals

class CalculateCartTotalsUseCase {
    operator fun invoke(cartItems: List<CartItem>): CartTotals {
        return CartCalculator.calculateTotals(cartItems)
    }

    fun calculateSubtotal(cartItems: List<CartItem>): Double {
        return CartCalculator.calculateSubtotal(cartItems)
    }

    fun calculateTotalItemCount(cartItems: List<CartItem>): Int {
        return CartCalculator.calculateTotalItemCount(cartItems)
    }

    fun isCartEmpty(cartItems: List<CartItem>): Boolean {
        return CartCalculator.isCartEmpty(cartItems)
    }
}