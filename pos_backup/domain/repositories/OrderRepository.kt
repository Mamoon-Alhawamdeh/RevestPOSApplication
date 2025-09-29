package com.revest.pos.domain.repositories

import com.revest.pos.domain.entities.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun createOrder(order: Order): Result<Unit>
    suspend fun getAllOrders(): List<Order>
    fun getAllOrdersFlow(): Flow<List<Order>>
    suspend fun getPendingOrders(): List<Order>
    fun getPendingOrdersFlow(): Flow<List<Order>>
    suspend fun getOrderById(orderId: String): Order?
    suspend fun updateOrderStatus(orderId: String, status: com.revest.pos.domain.entities.OrderStatus, syncedAt: Long? = null): Result<Unit>
}