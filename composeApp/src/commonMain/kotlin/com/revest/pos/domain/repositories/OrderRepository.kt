package com.revest.pos.domain.repositories

import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.entities.CartItem

interface OrderRepository {
    suspend fun getAllOrders(): List<Order>
    suspend fun getPendingOrders(): List<Order>
    suspend fun saveOrder(order: Order): Boolean
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, syncedAt: Long? = null): Boolean
    suspend fun getOrderById(orderId: String): Order?

    // Cart persistence methods
    suspend fun getAllCartItems(): List<CartItem>
    suspend fun saveCartItem(cartItem: CartItem): Boolean
    suspend fun updateCartItemQuantity(productId: String, quantity: Int): Boolean
    suspend fun removeCartItem(productId: String): Boolean
    suspend fun clearCart(): Boolean
}