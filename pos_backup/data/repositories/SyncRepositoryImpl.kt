package com.revest.pos.data.repositories

import com.revest.pos.data.datasources.RemoteOrderDataSource
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.repositories.SyncRepository

class SyncRepositoryImpl(
    private val remoteOrderDataSource: RemoteOrderDataSource
) : SyncRepository {

    override suspend fun syncOrder(order: Order): Result<Unit> {
        return remoteOrderDataSource.syncOrder(order)
    }

    override suspend fun syncAllPendingOrders(): Result<List<Order>> {
        // This will be called by the use case with the pending orders
        // The use case handles getting pending orders from OrderRepository
        return Result.success(emptyList())
    }

    override suspend fun simulateNetworkFailure(): Boolean {
        // This is handled in the MockEngine in KtorClient
        // The first attempt for each order will fail, subsequent attempts will succeed
        return false
    }
}