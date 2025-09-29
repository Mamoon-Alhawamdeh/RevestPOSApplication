package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.repositories.OrderRepository
import kotlinx.coroutines.flow.Flow

class GetPendingOrdersUseCase(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(): List<Order> {
        return orderRepository.getPendingOrders()
    }

    fun getPendingOrdersFlow(): Flow<List<Order>> {
        return orderRepository.getPendingOrdersFlow()
    }

    suspend fun getAllOrders(): List<Order> {
        return orderRepository.getAllOrders()
    }

    fun getAllOrdersFlow(): Flow<List<Order>> {
        return orderRepository.getAllOrdersFlow()
    }
}