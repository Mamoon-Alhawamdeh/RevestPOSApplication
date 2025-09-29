package com.revest.pos.data.datasources

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.revest.pos.database.POSDatabase
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalCartDataSource(private val database: POSDatabase) {

    fun getCartItemsFlow(): Flow<List<CartItem>> {
        return database.cartItemQueries.getAllCartItems()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { cartItems ->
                cartItems.map { cartItemEntity ->
                    CartItem(
                        id = cartItemEntity.id,
                        product = Product(
                            id = cartItemEntity.productId,
                            name = cartItemEntity.name,
                            price = cartItemEntity.price,
                            isTaxable = cartItemEntity.isTaxable != 0L,
                            stock = 0 // Stock not needed for cart items
                        ),
                        quantity = cartItemEntity.quantity.toInt(),
                        addedAt = cartItemEntity.addedAt
                    )
                }
            }
    }

    suspend fun getCartItems(): List<CartItem> = withContext(Dispatchers.IO) {
        database.cartItemQueries.getAllCartItems().executeAsList().map { cartItemEntity ->
            CartItem(
                id = cartItemEntity.id,
                product = Product(
                    id = cartItemEntity.productId,
                    name = cartItemEntity.name,
                    price = cartItemEntity.price,
                    isTaxable = cartItemEntity.isTaxable != 0L,
                    stock = 0 // Stock not needed for cart items
                ),
                quantity = cartItemEntity.quantity.toInt(),
                addedAt = cartItemEntity.addedAt
            )
        }
    }

    suspend fun getCartItemByProductId(productId: String): CartItem? = withContext(Dispatchers.IO) {
        database.cartItemQueries.getCartItemByProductId(productId).executeAsOneOrNull()?.let { cartItemEntity ->
            // Get product details separately since this query only returns cart item fields
            val product = database.productQueries.getProductById(productId).executeAsOneOrNull()
            if (product != null) {
                CartItem(
                    id = cartItemEntity.id,
                    product = Product(
                        id = cartItemEntity.productId,
                        name = product.name,
                        price = product.price,
                        isTaxable = product.isTaxable != 0L,
                        stock = product.stock.toInt()
                    ),
                    quantity = cartItemEntity.quantity.toInt(),
                    addedAt = cartItemEntity.addedAt
                )
            } else null
        }
    }

    suspend fun insertCartItem(cartItem: CartItem) = withContext(Dispatchers.IO) {
        database.cartItemQueries.insertCartItem(
            id = cartItem.id,
            productId = cartItem.product.id,
            quantity = cartItem.quantity.toLong(),
            addedAt = cartItem.addedAt
        )
    }

    suspend fun updateCartItemQuantity(productId: String, quantity: Int) = withContext(Dispatchers.IO) {
        database.cartItemQueries.updateCartItemQuantity(quantity.toLong(), productId)
    }

    suspend fun deleteCartItem(productId: String) = withContext(Dispatchers.IO) {
        database.cartItemQueries.deleteCartItem(productId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        database.cartItemQueries.clearCart()
    }
}