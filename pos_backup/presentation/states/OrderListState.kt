package com.revest.pos.presentation.states

import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.usecases.SyncStatus

data class OrderListState(
    val allOrders: List<Order> = emptyList(),
    val pendingOrders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSyncing: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus(0, 0, 0),
    val lastSyncTime: Long? = null,
    val syncMessage: String? = null
) {
    val isEmpty: Boolean
        get() = allOrders.isEmpty() && !isLoading

    val hasError: Boolean
        get() = error != null

    val hasPendingOrders: Boolean
        get() = pendingOrders.isNotEmpty()

    val canSync: Boolean
        get() = hasPendingOrders && !isSyncing

    val syncProgress: Float
        get() = if (syncStatus.totalOrders > 0) {
            syncStatus.syncedOrders.toFloat() / syncStatus.totalOrders.toFloat()
        } else 0f
}