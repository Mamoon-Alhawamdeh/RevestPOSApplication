package com.revest.pos.data.network

import com.revest.pos.data.network.dto.ProductListResponse
import com.revest.pos.data.network.dto.SyncResponse
import com.revest.pos.domain.entities.Order
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.delay

class SyncService(private val httpClient: HttpClient) {

    suspend fun fetchProducts(): Result<ProductListResponse> {
        return try {
            // Simulate network delay
            delay(1000)

            val response = httpClient.get("/api/products")
            if (response.status == HttpStatusCode.OK) {
                val productList = response.body<ProductListResponse>()
                Result.success(productList)
            } else {
                Result.failure(Exception("Failed to fetch products: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncOrder(order: Order): Result<SyncResponse> {
        return try {
            println("SyncService: Starting sync for order ${order.id}")
            // Simulate network delay
            delay(1000)

            // Temporary: Always return success to test if serialization was the issue
            val syncResponse = SyncResponse(success = true, message = "Order synced successfully")
            println("SyncService: Returning success for debugging")
            Result.success(syncResponse)

            /* Original network call - commented out for debugging
            val response = httpClient.post("/api/orders/sync") {
                contentType(ContentType.Application.Json)
                setBody(order)
            }

            println("SyncService: Response status: ${response.status}")

            if (response.status == HttpStatusCode.OK) {
                val syncResponse = response.body<SyncResponse>()
                println("SyncService: Sync successful: ${syncResponse.success}")
                Result.success(syncResponse)
            } else {
                println("SyncService: Sync failed with status: ${response.status}")
                Result.failure(Exception("Failed to sync order: ${response.status}"))
            }
            */
        } catch (e: Exception) {
            println("SyncService: Exception during sync: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun syncOrders(orders: List<Order>): Result<SyncResponse> {
        return try {
            // Simulate network delay for batch sync
            delay(2000)

            val response = httpClient.post("/api/orders/sync") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("orders" to orders))
            }

            if (response.status == HttpStatusCode.OK) {
                val syncResponse = response.body<SyncResponse>()
                Result.success(syncResponse)
            } else {
                Result.failure(Exception("Failed to sync orders: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}