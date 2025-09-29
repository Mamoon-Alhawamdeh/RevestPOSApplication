package com.revest.pos.data.repositories

import com.revest.pos.data.datasources.LocalProductDataSource
import com.revest.pos.data.datasources.RemoteProductDataSource
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.ProductRepository
import kotlinx.coroutines.flow.Flow

class ProductRepositoryImpl(
    private val localDataSource: LocalProductDataSource,
    private val remoteDataSource: RemoteProductDataSource
) : ProductRepository {

    override suspend fun getAllProducts(): Result<List<Product>> {
        return try {
            val localProducts = localDataSource.getAllProducts()
            if (localProducts.isNotEmpty()) {
                Result.success(localProducts)
            } else {
                // If local is empty, fetch from remote and cache
                refreshProducts().fold(
                    onSuccess = {
                        Result.success(localDataSource.getAllProducts())
                    },
                    onFailure = { exception ->
                        Result.failure(exception)
                    }
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllProductsFlow(): Flow<List<Product>> {
        return localDataSource.getAllProductsFlow()
    }

    override suspend fun getProductById(id: String): Result<Product?> {
        return try {
            val product = localDataSource.getProductById(id)
            Result.success(product)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshProducts(): Result<Unit> {
        return remoteDataSource.fetchProducts().fold(
            onSuccess = { products ->
                try {
                    // Clear existing products and insert new ones
                    localDataSource.clearAllProducts()
                    localDataSource.insertProducts(products)
                    Result.success(Unit)
                } catch (e: Exception) {
                    Result.failure(e)
                }
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    override suspend fun updateProductStock(productId: String, newStock: Int): Result<Unit> {
        return try {
            localDataSource.updateProductStock(productId, newStock)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}