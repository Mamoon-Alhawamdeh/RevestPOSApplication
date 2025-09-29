package com.revest.pos.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.revest.pos.domain.entities.CartItem
import com.revest.pos.presentation.ui.components.CartItemRow
import com.revest.pos.presentation.ui.components.LoadingIndicator
import com.revest.pos.presentation.ui.components.ErrorMessage
import com.revest.pos.presentation.viewmodels.CartState
import com.revest.pos.presentation.viewmodels.CartEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: CartState,
    onEvent: (CartEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Cart") }
        )

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }

            state.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorMessage(
                        message = state.error,
                        onRetry = { onEvent(CartEvent.LoadCart) }
                    )
                }
            }

            state.items.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyCartMessage()
                }
            }

            else -> {
                CartContent(
                    items = state.items,
                    subtotal = state.subtotal,
                    tax = state.tax,
                    discount = state.discount,
                    total = state.total,
                    onEvent = onEvent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmptyCartMessage() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your cart is empty",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Add some products to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CartContent(
    items: List<CartItem>,
    subtotal: Double,
    tax: Double,
    discount: Double,
    total: Double,
    onEvent: (CartEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items, key = { it.productId }) { item ->
                CartItemRow(
                    item = item,
                    onIncreaseQuantity = { onEvent(CartEvent.UpdateQuantity(item.productId, item.quantity + 1)) },
                    onDecreaseQuantity = { onEvent(CartEvent.UpdateQuantity(item.productId, item.quantity - 1)) },
                    onRemove = { onEvent(CartEvent.RemoveFromCart(item.productId)) }
                )
            }
        }

        CartSummary(
            subtotal = subtotal,
            tax = tax,
            discount = discount,
            total = total,
            onCheckout = { onEvent(CartEvent.Checkout) }
        )
    }
}

@Composable
private fun CartSummary(
    subtotal: Double,
    tax: Double,
    discount: Double,
    total: Double,
    onCheckout: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Order Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            SummaryRow(label = "Subtotal", amount = subtotal)
            SummaryRow(label = "Tax", amount = tax)
            if (discount > 0) {
                SummaryRow(label = "Discount", amount = -discount, isDiscount = true)
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            SummaryRow(
                label = "Total",
                amount = total,
                isTotal = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Checkout")
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    amount: Double,
    isTotal: Boolean = false,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = "$${String.format("%.2f", amount)}",
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = when {
                isDiscount -> MaterialTheme.colorScheme.primary
                isTotal -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}