package com.revest.pos.data.datasources

import com.revest.pos.data.network.dto.ProductDto
import com.revest.pos.data.network.dto.ProductListResponse
import com.revest.pos.domain.entities.Product
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.coroutines.delay

class RemoteProductDataSource(private val httpClient: HttpClient) {

    suspend fun fetchProducts(): Result<List<Product>> {
        return try {
            // Add small delay to simulate network latency
            delay(500)

            val response: ProductListResponse = httpClient.get("/api/products").body()

            val products = response.products.map { dto ->
                Product(
                    id = dto.id,
                    name = dto.name,
                    price = dto.price,
                    isTaxable = dto.isTaxable,
                    stock = dto.stock
                )
            }

            Result.success(products)
        } catch (e: Exception) {
            println("Failed to fetch products: ${e.message}")
            Result.failure(e)
        }
    }
}