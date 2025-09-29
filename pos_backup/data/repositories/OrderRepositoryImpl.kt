package com.revest.pos.data.repositories

import com.revest.pos.data.datasources.LocalOrderDataSource
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.repositories.OrderRepository
import kotlinx.coroutines.flow.Flow

class OrderRepositoryImpl(
    private val localOrderDataSource: LocalOrderDataSource
) : OrderRepository {

    override suspend fun createOrder(order: Order): Result<Unit> {
        return try {
            localOrderDataSource.insertOrder(order)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllOrders(): List<Order> {
        return localOrderDataSource.getAllOrders()
    }

    override fun getAllOrdersFlow(): Flow<List<Order>> {
        return localOrderDataSource.getAllOrdersFlow()
    }

    override suspend fun getPendingOrders(): List<Order> {
        return localOrderDataSource.getPendingOrders()
    }

    override fun getPendingOrdersFlow(): Flow<List<Order>> {
        return localOrderDataSource.getPendingOrdersFlow()
    }

    override suspend fun getOrderById(orderId: String): Order? {
        return localOrderDataSource.getOrderById(orderId)
    }

    override suspend fun updateOrderStatus(
        orderId: String,
        status: OrderStatus,
        syncedAt: Long?
    ): Result<Unit> {
        return try {
            localOrderDataSource.updateOrderStatus(orderId, status, syncedAt)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}