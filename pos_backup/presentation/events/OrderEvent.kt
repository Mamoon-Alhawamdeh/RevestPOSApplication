package com.revest.pos.presentation.events

sealed class OrderEvent {
    data object LoadOrders : OrderEvent()
    data object LoadPendingOrders : OrderEvent()
    data object SyncOrders : OrderEvent()
    data class ViewOrderDetails(val orderId: String) : OrderEvent()
    data object ClearError : OrderEvent()
    data object ClearSyncMessage : OrderEvent()
}