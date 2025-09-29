package com.revest.pos.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revest.pos.domain.usecases.GetPendingOrdersUseCase
import com.revest.pos.domain.usecases.SyncOrdersUseCase
import com.revest.pos.presentation.events.OrderEvent
import com.revest.pos.presentation.states.OrderListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class OrderListViewModel(
    private val getPendingOrdersUseCase: GetPendingOrdersUseCase,
    private val syncOrdersUseCase: SyncOrdersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OrderListState())
    val state: StateFlow<OrderListState> = _state.asStateFlow()

    init {
        observeOrders()
        loadOrders()
    }

    fun onEvent(event: OrderEvent) {
        when (event) {
            is OrderEvent.LoadOrders -> loadOrders()
            is OrderEvent.LoadPendingOrders -> loadPendingOrders()
            is OrderEvent.SyncOrders -> syncOrders()
            is OrderEvent.ViewOrderDetails -> viewOrderDetails(event.orderId)
            is OrderEvent.ClearError -> clearError()
            is OrderEvent.ClearSyncMessage -> clearSyncMessage()
        }
    }

    private fun observeOrders() {
        combine(
            getPendingOrdersUseCase.getAllOrdersFlow(),
            getPendingOrdersUseCase.getPendingOrdersFlow()
        ) { allOrders, pendingOrders ->
            val syncStatus = syncOrdersUseCase.getSyncStatus()
            _state.value = _state.value.copy(
                allOrders = allOrders,
                pendingOrders = pendingOrders,
                syncStatus = syncStatus,
                isLoading = false,
                error = null
            )
        }
        .catch { exception ->
            _state.value = _state.value.copy(
                isLoading = false,
                error = exception.message ?: "Failed to load orders"
            )
        }
        .launchIn(viewModelScope)
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            try {
                val allOrders = getPendingOrdersUseCase.getAllOrders()
                val pendingOrders = getPendingOrdersUseCase()
                val syncStatus = syncOrdersUseCase.getSyncStatus()

                _state.value = _state.value.copy(
                    allOrders = allOrders,
                    pendingOrders = pendingOrders,
                    syncStatus = syncStatus,
                    isLoading = false,
                    error = null
                )
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Failed to load orders"
                )
            }
        }
    }

    private fun loadPendingOrders() {
        viewModelScope.launch {
            try {
                val pendingOrders = getPendingOrdersUseCase()
                val syncStatus = syncOrdersUseCase.getSyncStatus()

                _state.value = _state.value.copy(
                    pendingOrders = pendingOrders,
                    syncStatus = syncStatus,
                    error = null
                )
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    error = exception.message ?: "Failed to load pending orders"
                )
            }
        }
    }

    private fun syncOrders() {
        if (!_state.value.canSync) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSyncing = true,
                error = null,
                syncMessage = null
            )

            syncOrdersUseCase().fold(
                onSuccess = { syncedOrders ->
                    val message = if (syncedOrders.isNotEmpty()) {
                        "Successfully synced ${syncedOrders.size} order(s)"
                    } else {
                        "No pending orders to sync"
                    }

                    _state.value = _state.value.copy(
                        isSyncing = false,
                        lastSyncTime = System.currentTimeMillis(),
                        syncMessage = message,
                        error = null
                    )

                    println("Sync completed: $message")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isSyncing = false,
                        error = exception.message ?: "Sync failed",
                        syncMessage = null
                    )
                    println("Sync failed: ${exception.message}")
                }
            )

            // Refresh sync status after sync attempt
            try {
                val syncStatus = syncOrdersUseCase.getSyncStatus()
                _state.value = _state.value.copy(syncStatus = syncStatus)
            } catch (e: Exception) {
                println("Failed to refresh sync status: ${e.message}")
            }
        }
    }

    private fun viewOrderDetails(orderId: String) {
        // This could navigate to order details screen
        // For now, we'll just log it
        println("Viewing details for order: $orderId")

        val order = _state.value.allOrders.find { it.id == orderId }
        if (order != null) {
            println("Order details: ${order.items.size} items, total: $${order.total}")
        }
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    private fun clearSyncMessage() {
        _state.value = _state.value.copy(syncMessage = null)
    }
}