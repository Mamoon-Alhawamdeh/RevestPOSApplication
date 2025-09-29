package com.revest.pos.ui.viewmodels

import com.revest.pos.data.SampleData
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderItem
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.OrderRepository
import com.revest.pos.data.network.SyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

data class POSUiState(
    val isOnline: Boolean = true,
    val isSyncing: Boolean = false,
    val cartItems: Map<String, CartItem> = emptyMap(),
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class POSViewModel(
    private val orderRepository: OrderRepository,
    private val syncService: SyncService
) {
    private val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(POSUiState())
    val uiState: StateFlow<POSUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
        loadCartItems()
    }

    // Computed properties for cart totals
    val cartItemsList: List<CartItem>
        get() = _uiState.value.cartItems.values.toList()

    val subtotal: Double
        get() = cartItemsList.sumOf { it.subtotal }

    val tax: Double
        get() = cartItemsList.filter { it.product.isTaxable }.sumOf { it.subtotal } * 0.10

    val discount: Double
        get() = if (subtotal >= 50.0) subtotal * 0.05 else 0.0

    val total: Double
        get() = subtotal + tax - discount

    // Actions
    fun toggleOnlineStatus() {
        _uiState.value = _uiState.value.copy(isOnline = !_uiState.value.isOnline)
        if (_uiState.value.isOnline) {
            syncPendingOrders()
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            val currentCartItems = _uiState.value.cartItems.toMutableMap()
            val existingItem = currentCartItems[product.id]

            if (existingItem != null) {
                val updatedItem = existingItem.copy(quantity = existingItem.quantity + 1)
                currentCartItems[product.id] = updatedItem
                orderRepository.updateCartItemQuantity(product.id, updatedItem.quantity)
            } else {
                val newItem = CartItem(
                    id = generateId(),
                    product = product,
                    quantity = 1,
                    addedAt = Clock.System.now().toEpochMilliseconds()
                )
                currentCartItems[product.id] = newItem
                orderRepository.saveCartItem(newItem)
            }

            _uiState.value = _uiState.value.copy(cartItems = currentCartItems)
        }
    }

    fun increaseQuantity(productId: String) {
        viewModelScope.launch {
            val currentCartItems = _uiState.value.cartItems.toMutableMap()
            currentCartItems[productId]?.let { item ->
                val updatedItem = item.copy(quantity = item.quantity + 1)
                currentCartItems[productId] = updatedItem
                orderRepository.updateCartItemQuantity(productId, updatedItem.quantity)
                _uiState.value = _uiState.value.copy(cartItems = currentCartItems)
            }
        }
    }

    fun decreaseQuantity(productId: String) {
        viewModelScope.launch {
            val currentCartItems = _uiState.value.cartItems.toMutableMap()
            currentCartItems[productId]?.let { item ->
                if (item.quantity > 1) {
                    val updatedItem = item.copy(quantity = item.quantity - 1)
                    currentCartItems[productId] = updatedItem
                    orderRepository.updateCartItemQuantity(productId, updatedItem.quantity)
                } else {
                    currentCartItems.remove(productId)
                    orderRepository.removeCartItem(productId)
                }
                _uiState.value = _uiState.value.copy(cartItems = currentCartItems)
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            val currentCartItems = _uiState.value.cartItems.toMutableMap()
            currentCartItems.remove(productId)
            orderRepository.removeCartItem(productId)
            _uiState.value = _uiState.value.copy(cartItems = currentCartItems)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            orderRepository.clearCart()
            _uiState.value = _uiState.value.copy(cartItems = emptyMap())
        }
    }

    fun checkout() {
        if (cartItemsList.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val order = Order(
                id = generateId(),
                items = cartItemsList.map { cartItem ->
                    OrderItem(
                        id = generateId(),
                        productId = cartItem.product.id,
                        productName = cartItem.product.name,
                        price = cartItem.product.price,
                        quantity = cartItem.quantity,
                        isTaxable = cartItem.product.isTaxable
                    )
                },
                subtotal = subtotal,
                tax = tax,
                discount = discount,
                total = total,
                status = OrderStatus.PENDING,
                createdAt = Clock.System.now().toEpochMilliseconds(),
                syncedAt = null
            )

            // Save to local database
            val saved = orderRepository.saveOrder(order)
            if (saved) {
                clearCart()
                loadOrders()

                if (_uiState.value.isOnline) {
                    syncOrder(order)
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to save order",
                    isLoading = false
                )
            }
        }
    }

    private fun loadOrders() {
        viewModelScope.launch {
            try {
                val orders = orderRepository.getAllOrders()
                _uiState.value = _uiState.value.copy(
                    orders = orders,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load orders: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            try {
                val cartItems = orderRepository.getAllCartItems()
                val cartItemsMap = cartItems.associateBy { it.product.id }
                _uiState.value = _uiState.value.copy(cartItems = cartItemsMap)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load cart: ${e.message}"
                )
            }
        }
    }

    private suspend fun syncOrder(order: Order) {
        _uiState.value = _uiState.value.copy(isSyncing = true)
        try {
            if (_uiState.value.isOnline) {
                // Online: Attempt to sync with Ktor
                println("POSViewModel: Attempting to sync order ${order.id} while online")
                val syncResult = syncService.syncOrder(order)
                if (syncResult.isSuccess) {
                    println("POSViewModel: Sync successful for order ${order.id}")
                    orderRepository.updateOrderStatus(order.id, OrderStatus.SYNCED, Clock.System.now().toEpochMilliseconds())
                } else {
                    println("POSViewModel: Sync failed for order ${order.id}: ${syncResult.exceptionOrNull()?.message}")
                    orderRepository.updateOrderStatus(order.id, OrderStatus.FAILED)
                }
            } else {
                // Offline: Keep as pending for later sync
                println("POSViewModel: Keeping order ${order.id} as PENDING (offline)")
                orderRepository.updateOrderStatus(order.id, OrderStatus.PENDING)
            }
            loadOrders()
        } catch (e: Exception) {
            println("POSViewModel: Exception during sync for order ${order.id}: ${e.message}")
            // Network error: Keep as pending if offline, mark failed if online
            if (_uiState.value.isOnline) {
                orderRepository.updateOrderStatus(order.id, OrderStatus.FAILED)
            } else {
                orderRepository.updateOrderStatus(order.id, OrderStatus.PENDING)
            }
            loadOrders()
        } finally {
            _uiState.value = _uiState.value.copy(isSyncing = false)
        }
    }

    fun syncPendingOrders() {
        if (!_uiState.value.isOnline || _uiState.value.isSyncing) return

        viewModelScope.launch {
            val pendingOrders = orderRepository.getPendingOrders()
            if (pendingOrders.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(isSyncing = true)
                try {
                    // Use actual Ktor batch sync
                    val syncResult = syncService.syncOrders(pendingOrders)
                    if (syncResult.isSuccess) {
                        // Mark all orders as synced
                        for (order in pendingOrders) {
                            orderRepository.updateOrderStatus(order.id, OrderStatus.SYNCED, Clock.System.now().toEpochMilliseconds())
                        }
                    } else {
                        // Mark all orders as failed
                        for (order in pendingOrders) {
                            orderRepository.updateOrderStatus(order.id, OrderStatus.FAILED)
                        }
                    }
                    loadOrders()
                } finally {
                    _uiState.value = _uiState.value.copy(isSyncing = false)
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun generateId(): String {
        return "pos_${Clock.System.now().toEpochMilliseconds()}_${(0..999).random()}"
    }
}