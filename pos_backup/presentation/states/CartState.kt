package com.revest.pos.presentation.states

import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.rules.CartTotals

data class CartState(
    val items: List<CartItem> = emptyList(),
    val totals: CartTotals = CartTotals(0.0, 0.0, 0.0, 0.0),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isCheckingOut: Boolean = false,
    val checkoutSuccess: Boolean = false
) {
    val isEmpty: Boolean
        get() = items.isEmpty()

    val itemCount: Int
        get() = items.sumOf { it.quantity }

    val hasError: Boolean
        get() = error != null

    val canCheckout: Boolean
        get() = items.isNotEmpty() && !isCheckingOut

    val hasDiscount: Boolean
        get() = totals.discount > 0.0
}