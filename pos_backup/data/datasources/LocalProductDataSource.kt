package com.revest.pos.data.datasources

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.revest.pos.database.POSDatabase
import com.revest.pos.domain.entities.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalProductDataSource(private val database: POSDatabase) {

    fun getAllProductsFlow(): Flow<List<Product>> {
        return database.productQueries.getAllProducts()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { products ->
                products.map { productEntity ->
                    Product(
                        id = productEntity.id,
                        name = productEntity.name,
                        price = productEntity.price,
                        isTaxable = productEntity.isTaxable != 0L,
                        stock = productEntity.stock.toInt()
                    )
                }
            }
    }

    suspend fun getAllProducts(): List<Product> = withContext(Dispatchers.IO) {
        database.productQueries.getAllProducts().executeAsList().map { productEntity ->
            Product(
                id = productEntity.id,
                name = productEntity.name,
                price = productEntity.price,
                isTaxable = productEntity.isTaxable != 0L,
                stock = productEntity.stock.toInt()
            )
        }
    }

    suspend fun getProductById(id: String): Product? = withContext(Dispatchers.IO) {
        database.productQueries.getProductById(id).executeAsOneOrNull()?.let { productEntity ->
            Product(
                id = productEntity.id,
                name = productEntity.name,
                price = productEntity.price,
                isTaxable = productEntity.isTaxable != 0L,
                stock = productEntity.stock.toInt()
            )
        }
    }

    suspend fun insertProducts(products: List<Product>) = withContext(Dispatchers.IO) {
        database.transaction {
            products.forEach { product ->
                database.productQueries.insertProduct(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    isTaxable = if (product.isTaxable) 1L else 0L,
                    stock = product.stock.toLong()
                )
            }
        }
    }

    suspend fun updateProductStock(productId: String, newStock: Int) = withContext(Dispatchers.IO) {
        database.productQueries.updateStock(newStock.toLong(), productId)
    }

    suspend fun clearAllProducts() = withContext(Dispatchers.IO) {
        database.productQueries.deleteAllProducts()
    }
}