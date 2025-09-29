package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.ProductRepository
import kotlinx.coroutines.flow.Flow

class GetProductsUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(): Result<List<Product>> {
        return productRepository.getAllProducts()
    }

    fun getProductsFlow(): Flow<List<Product>> {
        return productRepository.getAllProductsFlow()
    }

    suspend fun refreshProducts(): Result<Unit> {
        return productRepository.refreshProducts()
    }
}