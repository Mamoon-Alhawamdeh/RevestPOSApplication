package com.revest.pos.domain.repositories

import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItemsFlow(): Flow<List<CartItem>>
    suspend fun getCartItems(): List<CartItem>
    suspend fun addToCart(product: Product, quantity: Int = 1): Result<Unit>
    suspend fun removeFromCart(productId: String): Result<Unit>
    suspend fun updateQuantity(productId: String, quantity: Int): Result<Unit>
    suspend fun clearCart(): Result<Unit>
    suspend fun getCartItemByProductId(productId: String): CartItem?
}