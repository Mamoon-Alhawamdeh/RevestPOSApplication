package com.revest.pos.data.repositories

import com.revest.pos.database.POSDatabase
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderItem
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class OrderRepositoryImpl(
    private val database: POSDatabase
) : OrderRepository {

    override suspend fun getAllOrders(): List<Order> = withContext(Dispatchers.IO) {
        val orderRows = database.orderQueries.getAllOrders().executeAsList()
        orderRows.map { orderRow ->
            val items = database.orderQueries.getOrderItems(orderRow.id).executeAsList()
                .map { itemRow ->
                    OrderItem(
                        id = itemRow.id,
                        productId = itemRow.productId,
                        productName = itemRow.productName,
                        price = itemRow.price,
                        quantity = itemRow.quantity.toInt(),
                        isTaxable = itemRow.isTaxable == 1L
                    )
                }

            Order(
                id = orderRow.id,
                items = items,
                subtotal = orderRow.subtotal,
                tax = orderRow.tax,
                discount = orderRow.discount,
                total = orderRow.total,
                status = OrderStatus.valueOf(orderRow.status),
                createdAt = orderRow.createdAt,
                syncedAt = orderRow.syncedAt
            )
        }
    }

    override suspend fun getPendingOrders(): List<Order> = withContext(Dispatchers.IO) {
        val orderRows = database.orderQueries.getPendingOrders().executeAsList()
        orderRows.map { orderRow ->
            val items = database.orderQueries.getOrderItems(orderRow.id).executeAsList()
                .map { itemRow ->
                    OrderItem(
                        id = itemRow.id,
                        productId = itemRow.productId,
                        productName = itemRow.productName,
                        price = itemRow.price,
                        quantity = itemRow.quantity.toInt(),
                        isTaxable = itemRow.isTaxable == 1L
                    )
                }

            Order(
                id = orderRow.id,
                items = items,
                subtotal = orderRow.subtotal,
                tax = orderRow.tax,
                discount = orderRow.discount,
                total = orderRow.total,
                status = OrderStatus.valueOf(orderRow.status),
                createdAt = orderRow.createdAt,
                syncedAt = orderRow.syncedAt
            )
        }
    }

    override suspend fun saveOrder(order: Order): Boolean = withContext(Dispatchers.IO) {
        try {
            database.transaction {
                // Insert order
                database.orderQueries.insertOrder(
                    id = order.id,
                    subtotal = order.subtotal,
                    tax = order.tax,
                    discount = order.discount,
                    total = order.total,
                    status = order.status.name,
                    createdAt = order.createdAt,
                    syncedAt = order.syncedAt
                )

                // Insert order items
                order.items.forEach { item ->
                    database.orderQueries.insertOrderItem(
                        id = item.id,
                        orderId = order.id,
                        productId = item.productId,
                        productName = item.productName,
                        price = item.price,
                        quantity = item.quantity.toLong(),
                        isTaxable = if (item.isTaxable) 1L else 0L
                    )
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus, syncedAt: Long?): Boolean =
        withContext(Dispatchers.IO) {
            try {
                database.orderQueries.updateOrderStatus(
                    status = status.name,
                    syncedAt = syncedAt,
                    id = orderId
                )
                true
            } catch (e: Exception) {
                false
            }
        }

    override suspend fun getOrderById(orderId: String): Order? = withContext(Dispatchers.IO) {
        try {
            val orderRow = database.orderQueries.getOrderById(orderId).executeAsOneOrNull()
                ?: return@withContext null

            val items = database.orderQueries.getOrderItems(orderRow.id).executeAsList()
                .map { itemRow ->
                    OrderItem(
                        id = itemRow.id,
                        productId = itemRow.productId,
                        productName = itemRow.productName,
                        price = itemRow.price,
                        quantity = itemRow.quantity.toInt(),
                        isTaxable = itemRow.isTaxable == 1L
                    )
                }

            Order(
                id = orderRow.id,
                items = items,
                subtotal = orderRow.subtotal,
                tax = orderRow.tax,
                discount = orderRow.discount,
                total = orderRow.total,
                status = OrderStatus.valueOf(orderRow.status),
                createdAt = orderRow.createdAt,
                syncedAt = orderRow.syncedAt
            )
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getAllCartItems(): List<CartItem> = withContext(Dispatchers.IO) {
        try {
            database.cartItemQueries.getAllCartItems().executeAsList().mapNotNull { cartRow ->
                val productRow = database.productQueries.getProductById(cartRow.productId).executeAsOneOrNull()
                    ?: return@mapNotNull null

                CartItem(
                    id = cartRow.id,
                    product = Product(
                        id = productRow.id,
                        name = productRow.name,
                        price = productRow.price,
                        isTaxable = productRow.isTaxable == 1L,
                        stock = productRow.stock.toInt()
                    ),
                    quantity = cartRow.quantity.toInt(),
                    addedAt = cartRow.addedAt
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveCartItem(cartItem: CartItem): Boolean = withContext(Dispatchers.IO) {
        try {
            database.cartItemQueries.insertCartItem(
                id = cartItem.id,
                productId = cartItem.product.id,
                quantity = cartItem.quantity.toLong(),
                addedAt = cartItem.addedAt
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun updateCartItemQuantity(productId: String, quantity: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            database.cartItemQueries.updateCartItemQuantity(
                quantity = quantity.toLong(),
                productId = productId
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun removeCartItem(productId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            database.cartItemQueries.deleteCartItem(productId)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun clearCart(): Boolean = withContext(Dispatchers.IO) {
        try {
            database.cartItemQueries.clearCart()
            true
        } catch (e: Exception) {
            false
        }
    }
}