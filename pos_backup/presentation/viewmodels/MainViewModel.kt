package com.revest.pos.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revest.pos.domain.usecases.GetPendingOrdersUseCase
import com.revest.pos.domain.usecases.GetProductsUseCase
import com.revest.pos.domain.usecases.SyncOrdersUseCase
import com.revest.pos.presentation.events.AppEvent
import com.revest.pos.presentation.states.AppState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val getPendingOrdersUseCase: GetPendingOrdersUseCase,
    private val syncOrdersUseCase: SyncOrdersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        initialize()
    }

    fun onEvent(event: AppEvent) {
        when (event) {
            is AppEvent.Initialize -> initialize()
            is AppEvent.ToggleOnlineStatus -> toggleOnlineStatus(event.isOnline)
            is AppEvent.NavigateToScreen -> navigateToScreen(event.screen)
            is AppEvent.ShowBottomSheet -> showBottomSheet(event.content)
            is AppEvent.HideBottomSheet -> hideBottomSheet()
            is AppEvent.ShowGlobalError -> showGlobalError(event.message)
            is AppEvent.ClearGlobalError -> clearGlobalError()
            is AppEvent.SetGlobalLoading -> setGlobalLoading(event.isLoading)
        }
    }

    private fun initialize() {
        viewModelScope.launch {
            _state.value = _state.value.copy(globalLoading = true)

            try {
                // Initialize products
                getProductsUseCase.refreshProducts().fold(
                    onSuccess = {
                        println("Products initialized successfully")
                    },
                    onFailure = { exception ->
                        println("Failed to initialize products: ${exception.message}")
                        // Don't show error for initialization - products can be loaded later
                    }
                )

                _state.value = _state.value.copy(
                    isInitialized = true,
                    globalLoading = false,
                    globalError = null
                )

                println("App initialization completed")

            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    globalLoading = false,
                    globalError = "App initialization failed: ${exception.message}"
                )
            }
        }
    }

    private fun toggleOnlineStatus(isOnline: Boolean) {
        _state.value = _state.value.copy(isOnline = isOnline)

        println("Network status changed: ${if (isOnline) "Online" else "Offline"}")

        // Auto-sync when coming back online
        if (isOnline) {
            autoSync()
        }
    }

    private fun autoSync() {
        viewModelScope.launch {
            try {
                val pendingOrders = getPendingOrdersUseCase()
                if (pendingOrders.isNotEmpty()) {
                    println("Auto-syncing ${pendingOrders.size} pending orders...")

                    syncOrdersUseCase().fold(
                        onSuccess = { syncedOrders ->
                            println("Auto-sync completed: ${syncedOrders.size} orders synced")
                        },
                        onFailure = { exception ->
                            println("Auto-sync failed: ${exception.message}")
                            // Don't show global error for auto-sync failures
                        }
                    )
                }
            } catch (exception: Exception) {
                println("Auto-sync error: ${exception.message}")
            }
        }
    }

    private fun navigateToScreen(screen: String) {
        _state.value = _state.value.copy(currentScreen = screen)
        println("Navigated to screen: $screen")
    }

    private fun showBottomSheet(content: String) {
        _state.value = _state.value.copy(
            showBottomSheet = true,
            bottomSheetContent = content
        )
    }

    private fun hideBottomSheet() {
        _state.value = _state.value.copy(
            showBottomSheet = false,
            bottomSheetContent = null
        )
    }

    private fun showGlobalError(message: String) {
        _state.value = _state.value.copy(globalError = message)
    }

    private fun clearGlobalError() {
        _state.value = _state.value.copy(globalError = null)
    }

    private fun setGlobalLoading(isLoading: Boolean) {
        _state.value = _state.value.copy(globalLoading = isLoading)
    }

    // Utility functions that can be called by UI
    fun getCurrentNetworkStatus(): String = _state.value.networkStatus

    fun isAppReady(): Boolean = _state.value.isInitialized && !_state.value.globalLoading

    fun triggerManualSync() {
        if (!_state.value.isOnline) {
            showGlobalError("Cannot sync while offline")
            return
        }

        viewModelScope.launch {
            setGlobalLoading(true)

            syncOrdersUseCase().fold(
                onSuccess = { syncedOrders ->
                    setGlobalLoading(false)
                    if (syncedOrders.isNotEmpty()) {
                        showGlobalError("Successfully synced ${syncedOrders.size} order(s)")
                        // Clear success message after 3 seconds
                        kotlinx.coroutines.delay(3000)
                        clearGlobalError()
                    }
                },
                onFailure = { exception ->
                    setGlobalLoading(false)
                    showGlobalError("Sync failed: ${exception.message}")
                }
            )
        }
    }
}