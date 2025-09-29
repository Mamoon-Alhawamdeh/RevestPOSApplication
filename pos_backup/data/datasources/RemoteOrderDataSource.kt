package com.revest.pos.data.datasources

import com.revest.pos.data.network.dto.OrderDto
import com.revest.pos.data.network.dto.OrderItemDto
import com.revest.pos.data.network.dto.SyncResponse
import com.revest.pos.domain.entities.Order
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.delay

class RemoteOrderDataSource(private val httpClient: HttpClient) {

    suspend fun syncOrder(order: Order): Result<Unit> {
        return try {
            // Add small delay to simulate network latency
            delay(300)

            val orderDto = OrderDto(
                id = order.id,
                items = order.items.map { item ->
                    OrderItemDto(
                        id = item.id,
                        productId = item.productId,
                        productName = item.productName,
                        price = item.price,
                        quantity = item.quantity,
                        isTaxable = item.isTaxable
                    )
                },
                subtotal = order.subtotal,
                tax = order.tax,
                discount = order.discount,
                total = order.total,
                createdAt = order.createdAt
            )

            val response: SyncResponse = httpClient.post("/api/orders") {
                contentType(ContentType.Application.Json)
                setBody(orderDto)
            }.body()

            if (response.success) {
                println("Order ${order.id} synced successfully: ${response.message}")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Sync failed: ${response.message}"))
            }

        } catch (e: Exception) {
            println("Failed to sync order ${order.id}: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun batchSyncOrders(orders: List<Order>): Result<List<Order>> {
        return try {
            val syncedOrders = mutableListOf<Order>()
            val failedOrders = mutableListOf<Order>()

            orders.forEach { order ->
                syncOrder(order).fold(
                    onSuccess = {
                        syncedOrders.add(order)
                    },
                    onFailure = {
                        failedOrders.add(order)
                    }
                )
            }

            when {
                failedOrders.isEmpty() -> Result.success(syncedOrders)
                syncedOrders.isEmpty() -> Result.failure(Exception("All orders failed to sync"))
                else -> {
                    println("Partial sync success: ${syncedOrders.size} synced, ${failedOrders.size} failed")
                    Result.success(syncedOrders) // Return partial success
                }
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}