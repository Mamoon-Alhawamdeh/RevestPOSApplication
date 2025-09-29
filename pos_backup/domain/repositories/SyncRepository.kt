package com.revest.pos.domain.repositories

import com.revest.pos.domain.entities.Order

interface SyncRepository {
    suspend fun syncOrder(order: Order): Result<Unit>
    suspend fun syncAllPendingOrders(): Result<List<Order>>
    suspend fun simulateNetworkFailure(): Boolean
}