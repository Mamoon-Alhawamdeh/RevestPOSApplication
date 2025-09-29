package com.revest.pos.ui.viewmodels

import androidx.compose.runtime.*
import com.revest.pos.data.SampleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.entities.Product
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock

class SimplePOSViewModel {
    private val viewModelScope = CoroutineScope(Dispatchers.Main)
    // App State
    var isOnline by mutableStateOf(true)
        private set

    var isSyncing by mutableStateOf(false)
        private set

    // Cart State
    private val _cartItems = mutableStateMapOf<String, CartItem>()
    val cartItems: Map<String, CartItem> = _cartItems

    // Orders State
    private val _orders = mutableStateListOf<Order>()
    val orders: List<Order> = _orders

    // Computed properties for cart totals
    val cartItemsList: List<CartItem>
        get() = _cartItems.values.toList()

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
        isOnline = !isOnline
        if (isOnline) {
            syncPendingOrders()
        }
    }

    fun addToCart(product: Product) {
        val existingItem = _cartItems[product.id]
        if (existingItem != null) {
            _cartItems[product.id] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            _cartItems[product.id] = CartItem(
                id = generateId(),
                product = product,
                quantity = 1,
                addedAt = Clock.System.now().toEpochMilliseconds()
            )
        }
    }

    fun increaseQuantity(productId: String) {
        _cartItems[productId]?.let { item ->
            _cartItems[productId] = item.copy(quantity = item.quantity + 1)
        }
    }

    fun decreaseQuantity(productId: String) {
        _cartItems[productId]?.let { item ->
            if (item.quantity > 1) {
                _cartItems[productId] = item.copy(quantity = item.quantity - 1)
            } else {
                _cartItems.remove(productId)
            }
        }
    }

    fun removeFromCart(productId: String) {
        _cartItems.remove(productId)
    }

    fun clearCart() {
        _cartItems.clear()
    }

    suspend fun checkout() {
        if (cartItemsList.isEmpty()) return

        val order = Order(
            id = generateId(),
            items = cartItemsList.map { cartItem ->
                com.revest.pos.domain.entities.OrderItem(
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
            status = if (isOnline) OrderStatus.PENDING else OrderStatus.PENDING,
            createdAt = Clock.System.now().toEpochMilliseconds(),
            syncedAt = null
        )

        _orders.add(0, order) // Add to beginning of list
        clearCart()

        if (isOnline) {
            syncOrder(order)
        }
    }

    private suspend fun syncOrder(order: Order) {
        isSyncing = true
        try {
            // Simulate network delay
            delay(1000)

            // Simulate transient failure on first attempt (as required by PDF)
            if (orders.count { it.status == OrderStatus.SYNCED } == 0) {
                delay(500)
                // First attempt fails
                updateOrderStatus(order.id, OrderStatus.FAILED)
                delay(1000)
                // Retry succeeds
                updateOrderStatus(order.id, OrderStatus.SYNCED, Clock.System.now().toEpochMilliseconds())
            } else {
                // Subsequent orders succeed immediately
                updateOrderStatus(order.id, OrderStatus.SYNCED, Clock.System.now().toEpochMilliseconds())
            }
        } catch (e: Exception) {
            updateOrderStatus(order.id, OrderStatus.FAILED)
        } finally {
            isSyncing = false
        }
    }

    fun syncPendingOrders() {
        if (!isOnline || isSyncing) return

        val pendingOrders = _orders.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.FAILED }
        if (pendingOrders.isNotEmpty()) {
            // Launch sync for all pending orders
            viewModelScope.launch {
                isSyncing = true
                try {
                    for (order in pendingOrders) {
                        delay(500) // Simulate network delay between orders
                        updateOrderStatus(order.id, OrderStatus.SYNCED, Clock.System.now().toEpochMilliseconds())
                    }
                } finally {
                    isSyncing = false
                }
            }
        }
    }

    private fun updateOrderStatus(orderId: String, status: OrderStatus, syncedAt: Long? = null) {
        val index = _orders.indexOfFirst { it.id == orderId }
        if (index >= 0) {
            _orders[index] = _orders[index].copy(status = status, syncedAt = syncedAt)
        }
    }

    private fun generateId(): String {
        return "pos_${Clock.System.now().toEpochMilliseconds()}_${(0..999).random()}"
    }
}