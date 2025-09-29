package com.revest.pos.domain.repositories

import com.revest.pos.domain.entities.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
    fun getAllProductsFlow(): Flow<List<Product>>
    suspend fun getProductById(id: String): Result<Product?>
    suspend fun refreshProducts(): Result<Unit>
    suspend fun updateProductStock(productId: String, newStock: Int): Result<Unit>
}