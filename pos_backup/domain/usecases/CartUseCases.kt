package com.revest.pos.domain.usecases

import com.revest.pos.domain.entities.CartItem
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.repositories.CartRepository
import kotlinx.coroutines.flow.Flow

class AddToCartUseCase(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(product: Product, quantity: Int = 1): Result<Unit> {
        return if (product.isInStock() && quantity <= product.stock) {
            cartRepository.addToCart(product, quantity)
        } else {
            Result.failure(IllegalArgumentException("Product is out of stock or insufficient quantity"))
        }
    }
}

class RemoveFromCartUseCase(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(productId: String): Result<Unit> {
        return cartRepository.removeFromCart(productId)
    }
}

class UpdateCartItemQuantityUseCase(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(productId: String, quantity: Int): Result<Unit> {
        return if (quantity > 0) {
            cartRepository.updateQuantity(productId, quantity)
        } else {
            cartRepository.removeFromCart(productId)
        }
    }
}

class GetCartItemsUseCase(
    private val cartRepository: CartRepository
) {
    fun getCartItemsFlow(): Flow<List<CartItem>> {
        return cartRepository.getCartItemsFlow()
    }

    suspend fun getCartItems(): List<CartItem> {
        return cartRepository.getCartItems()
    }
}

class ClearCartUseCase(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return cartRepository.clearCart()
    }
}