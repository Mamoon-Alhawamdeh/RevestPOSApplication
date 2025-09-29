package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.repositories.OrderRepository
import com.revest.pos.domain.repositories.SyncRepository

class SyncOrdersUseCase(
    private val orderRepository: OrderRepository,
    private val syncRepository: SyncRepository
) {
    suspend operator fun invoke(): Result<List<Order>> {
        return try {
            val pendingOrders = orderRepository.getPendingOrders()

            if (pendingOrders.isEmpty()) {
                return Result.success(emptyList())
            }

            val syncedOrders = mutableListOf<Order>()
            val failedOrders = mutableListOf<Order>()

            pendingOrders.forEach { order ->
                syncRepository.syncOrder(order).fold(
                    onSuccess = {
                        // Mark order as synced
                        orderRepository.updateOrderStatus(order.id, OrderStatus.SYNCED, System.currentTimeMillis())
                        syncedOrders.add(order.markAsSynced())
                        println("Order ${order.id} synced successfully")
                    },
                    onFailure = { exception ->
                        // Mark order as failed
                        orderRepository.updateOrderStatus(order.id, OrderStatus.FAILED)
                        failedOrders.add(order.markAsFailed())
                        println("Failed to sync order ${order.id}: ${exception.message}")
                    }
                )
            }

            when {
                failedOrders.isEmpty() -> Result.success(syncedOrders)
                syncedOrders.isEmpty() -> Result.failure(Exception("All orders failed to sync"))
                else -> Result.success(syncedOrders) // Partial success
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSyncStatus(): SyncStatus {
        val pendingOrders = orderRepository.getPendingOrders()
        val allOrders = orderRepository.getAllOrders()

        return SyncStatus(
            totalOrders = allOrders.size,
            pendingOrders = pendingOrders.size,
            syncedOrders = allOrders.count { it.isSynced() }
        )
    }
}

data class SyncStatus(
    val totalOrders: Int,
    val pendingOrders: Int,
    val syncedOrders: Int
)