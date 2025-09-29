package com.revest.pos.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revest.pos.domain.usecases.AddToCartUseCase
import com.revest.pos.domain.usecases.CalculateCartTotalsUseCase
import com.revest.pos.domain.usecases.CheckoutUseCase
import com.revest.pos.domain.usecases.ClearCartUseCase
import com.revest.pos.domain.usecases.GetCartItemsUseCase
import com.revest.pos.domain.usecases.RemoveFromCartUseCase
import com.revest.pos.domain.usecases.UpdateCartItemQuantityUseCase
import com.revest.pos.presentation.events.CartEvent
import com.revest.pos.presentation.states.CartState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CartViewModel(
    private val getCartItemsUseCase: GetCartItemsUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val updateCartItemQuantityUseCase: UpdateCartItemQuantityUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val calculateCartTotalsUseCase: CalculateCartTotalsUseCase,
    private val checkoutUseCase: CheckoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()

    init {
        observeCartItems()
    }

    fun onEvent(event: CartEvent) {
        when (event) {
            is CartEvent.LoadCart -> loadCart()
            is CartEvent.AddItem -> addItem(event.product, event.quantity)
            is CartEvent.RemoveItem -> removeItem(event.productId)
            is CartEvent.UpdateQuantity -> updateQuantity(event.productId, event.quantity)
            is CartEvent.IncreaseQuantity -> increaseQuantity(event.productId)
            is CartEvent.DecreaseQuantity -> decreaseQuantity(event.productId)
            is CartEvent.ClearCart -> clearCart()
            is CartEvent.Checkout -> checkout()
            is CartEvent.ClearError -> clearError()
            is CartEvent.ClearCheckoutSuccess -> clearCheckoutSuccess()
        }
    }

    private fun observeCartItems() {
        getCartItemsUseCase.getCartItemsFlow()
            .catch { exception ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Failed to load cart"
                )
            }
            .onEach { cartItems ->
                val totals = calculateCartTotalsUseCase(cartItems)
                _state.value = _state.value.copy(
                    items = cartItems,
                    totals = totals,
                    isLoading = false,
                    error = null
                )
            }
            .launchIn(viewModelScope)
    }

    private fun loadCart() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val cartItems = getCartItemsUseCase.getCartItems()
                val totals = calculateCartTotalsUseCase(cartItems)
                _state.value = _state.value.copy(
                    items = cartItems,
                    totals = totals,
                    isLoading = false,
                    error = null
                )
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Failed to load cart"
                )
            }
        }
    }

    private fun addItem(product: com.revest.pos.domain.entities.Product, quantity: Int) {
        viewModelScope.launch {
            addToCartUseCase(product, quantity).fold(
                onSuccess = {
                    println("Added ${product.name} to cart (quantity: $quantity)")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to add item to cart"
                    )
                }
            )
        }
    }

    private fun removeItem(productId: String) {
        viewModelScope.launch {
            removeFromCartUseCase(productId).fold(
                onSuccess = {
                    println("Removed item from cart: $productId")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to remove item from cart"
                    )
                }
            )
        }
    }

    private fun updateQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            updateCartItemQuantityUseCase(productId, quantity).fold(
                onSuccess = {
                    println("Updated quantity for $productId to $quantity")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to update quantity"
                    )
                }
            )
        }
    }

    private fun increaseQuantity(productId: String) {
        val currentItem = _state.value.items.find { it.product.id == productId }
        if (currentItem != null && currentItem.canIncreaseQuantity()) {
            updateQuantity(productId, currentItem.quantity + 1)
        }
    }

    private fun decreaseQuantity(productId: String) {
        val currentItem = _state.value.items.find { it.product.id == productId }
        if (currentItem != null) {
            if (currentItem.quantity > 1) {
                updateQuantity(productId, currentItem.quantity - 1)
            } else {
                removeItem(productId)
            }
        }
    }

    private fun clearCart() {
        viewModelScope.launch {
            clearCartUseCase().fold(
                onSuccess = {
                    println("Cart cleared successfully")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        error = exception.message ?: "Failed to clear cart"
                    )
                }
            )
        }
    }

    private fun checkout() {
        if (!_state.value.canCheckout) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isCheckingOut = true, error = null)

            checkoutUseCase().fold(
                onSuccess = { order ->
                    _state.value = _state.value.copy(
                        isCheckingOut = false,
                        checkoutSuccess = true,
                        error = null
                    )
                    println("Checkout successful! Order ID: ${order.id}")
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isCheckingOut = false,
                        error = exception.message ?: "Checkout failed"
                    )
                }
            )
        }
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    private fun clearCheckoutSuccess() {
        _state.value = _state.value.copy(checkoutSuccess = false)
    }
}