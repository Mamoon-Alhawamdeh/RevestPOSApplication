package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderItem
import com.revest.pos.domain.repositories.CartRepository
import com.revest.pos.domain.repositories.OrderRepository
import com.revest.pos.domain.rules.CartCalculator

class CheckoutUseCase(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(): Result<Order> {
        return try {
            val cartItems = cartRepository.getCartItems()

            if (cartItems.isEmpty()) {
                return Result.failure(IllegalStateException("Cart is empty"))
            }

            val totals = CartCalculator.calculateTotals(cartItems)
            val orderItems = cartItems.map { OrderItem.fromCartItem(it) }

            val order = Order.create(
                items = orderItems,
                subtotal = totals.subtotal,
                tax = totals.tax,
                discount = totals.discount,
                total = totals.total
            )

            orderRepository.createOrder(order).fold(
                onSuccess = {
                    // Clear cart after successful order creation
                    cartRepository.clearCart()
                    Result.success(order)
                },
                onFailure = { exception ->
                    Result.failure(exception)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}