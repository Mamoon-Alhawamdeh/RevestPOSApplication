package com.revest.pos.data.repositories

import com.benasher44.uuid.uuid4
import com.revest.pos.data.datasources.LocalCartDataSource
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.CartRepository
import kotlinx.coroutines.flow.Flow

class CartRepositoryImpl(
    private val localCartDataSource: LocalCartDataSource
) : CartRepository {

    override fun getCartItemsFlow(): Flow<List<CartItem>> {
        return localCartDataSource.getCartItemsFlow()
    }

    override suspend fun getCartItems(): List<CartItem> {
        return localCartDataSource.getCartItems()
    }

    override suspend fun addToCart(product: Product, quantity: Int): Result<Unit> {
        return try {
            val existingCartItem = localCartDataSource.getCartItemByProductId(product.id)

            if (existingCartItem != null) {
                // Update existing item quantity
                val newQuantity = existingCartItem.quantity + quantity
                localCartDataSource.updateCartItemQuantity(product.id, newQuantity)
            } else {
                // Add new item to cart
                val cartItem = CartItem(
                    id = uuid4().toString(),
                    product = product,
                    quantity = quantity,
                    addedAt = System.currentTimeMillis()
                )
                localCartDataSource.insertCartItem(cartItem)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFromCart(productId: String): Result<Unit> {
        return try {
            localCartDataSource.deleteCartItem(productId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int): Result<Unit> {
        return try {
            if (quantity <= 0) {
                localCartDataSource.deleteCartItem(productId)
            } else {
                localCartDataSource.updateCartItemQuantity(productId, quantity)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCart(): Result<Unit> {
        return try {
            localCartDataSource.clearCart()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCartItemByProductId(productId: String): CartItem? {
        return localCartDataSource.getCartItemByProductId(productId)
    }
}