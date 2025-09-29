package com.revest.pos.data.database

import app.cash.sqldelight.db.SqlDriver
import com.revest.pos.database.POSDatabase
import com.revest.pos.data.SampleData

expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DatabaseDriverFactory): POSDatabase {
    val driver = driverFactory.createDriver()
    val database = POSDatabase(driver)

    // Initialize with sample products if empty
    try {
        val existingProducts = database.productQueries.getAllProducts().executeAsList()
        if (existingProducts.isEmpty()) {
            SampleData.products.forEach { product ->
                database.productQueries.insertProduct(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    isTaxable = if (product.isTaxable) 1L else 0L,
                    stock = product.stock.toLong()
                )
            }
        }
    } catch (e: Exception) {
        // Ignore initialization errors
    }

    return database
}