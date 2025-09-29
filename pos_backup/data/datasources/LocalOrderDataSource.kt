package com.revest.pos.data.datasources

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.revest.pos.database.POSDatabase
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderItem
import com.revest.pos.domain.entities.OrderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalOrderDataSource(private val database: POSDatabase) {

    fun getAllOrdersFlow(): Flow<List<Order>> {
        return database.orderQueries.getAllOrders()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { orders ->
                orders.map { orderEntity ->
                    val orderItems = getOrderItems(orderEntity.id)
                    Order(
                        id = orderEntity.id,
                        items = orderItems,
                        subtotal = orderEntity.subtotal,
                        tax = orderEntity.tax,
                        discount = orderEntity.discount,
                        total = orderEntity.total,
                        status = OrderStatus.valueOf(orderEntity.status),
                        createdAt = orderEntity.createdAt,
                        syncedAt = orderEntity.syncedAt
                    )
                }
            }
    }

    fun getPendingOrdersFlow(): Flow<List<Order>> {
        return database.orderQueries.getPendingOrders()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { orders ->
                orders.map { orderEntity ->
                    val orderItems = getOrderItems(orderEntity.id)
                    Order(
                        id = orderEntity.id,
                        items = orderItems,
                        subtotal = orderEntity.subtotal,
                        tax = orderEntity.tax,
                        discount = orderEntity.discount,
                        total = orderEntity.total,
                        status = OrderStatus.valueOf(orderEntity.status),
                        createdAt = orderEntity.createdAt,
                        syncedAt = orderEntity.syncedAt
                    )
                }
            }
    }

    suspend fun getAllOrders(): List<Order> = withContext(Dispatchers.IO) {
        database.orderQueries.getAllOrders().executeAsList().map { orderEntity ->
            val orderItems = getOrderItems(orderEntity.id)
            Order(
                id = orderEntity.id,
                items = orderItems,
                subtotal = orderEntity.subtotal,
                tax = orderEntity.tax,
                discount = orderEntity.discount,
                total = orderEntity.total,
                status = OrderStatus.valueOf(orderEntity.status),
                createdAt = orderEntity.createdAt,
                syncedAt = orderEntity.syncedAt
            )
        }
    }

    suspend fun getPendingOrders(): List<Order> = withContext(Dispatchers.IO) {
        database.orderQueries.getPendingOrders().executeAsList().map { orderEntity ->
            val orderItems = getOrderItems(orderEntity.id)
            Order(
                id = orderEntity.id,
                items = orderItems,
                subtotal = orderEntity.subtotal,
                tax = orderEntity.tax,
                discount = orderEntity.discount,
                total = orderEntity.total,
                status = OrderStatus.valueOf(orderEntity.status),
                createdAt = orderEntity.createdAt,
                syncedAt = orderEntity.syncedAt
            )
        }
    }

    suspend fun getOrderById(orderId: String): Order? = withContext(Dispatchers.IO) {
        database.orderQueries.getOrderById(orderId).executeAsOneOrNull()?.let { orderEntity ->
            val orderItems = getOrderItems(orderEntity.id)
            Order(
                id = orderEntity.id,
                items = orderItems,
                subtotal = orderEntity.subtotal,
                tax = orderEntity.tax,
                discount = orderEntity.discount,
                total = orderEntity.total,
                status = OrderStatus.valueOf(orderEntity.status),
                createdAt = orderEntity.createdAt,
                syncedAt = orderEntity.syncedAt
            )
        }
    }

    suspend fun insertOrder(order: Order) = withContext(Dispatchers.IO) {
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
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, syncedAt: Long?) = withContext(Dispatchers.IO) {
        database.orderQueries.updateOrderStatus(status.name, syncedAt, orderId)
    }

    private suspend fun getOrderItems(orderId: String): List<OrderItem> = withContext(Dispatchers.IO) {
        database.orderQueries.getOrderItems(orderId).executeAsList().map { orderItemEntity ->
            OrderItem(
                id = orderItemEntity.id,
                productId = orderItemEntity.productId,
                productName = orderItemEntity.productName,
                price = orderItemEntity.price,
                quantity = orderItemEntity.quantity.toInt(),
                isTaxable = orderItemEntity.isTaxable != 0L
            )
        }
    }
}