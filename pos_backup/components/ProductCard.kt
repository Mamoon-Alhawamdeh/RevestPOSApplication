package com.revest.pos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.revest.pos.domain.entities.Product
import com.revest.pos.domain.rules.CartCalculator
import com.revest.pos.ui.theme.Spacing
import com.revest.pos.ui.theme.TaxGray

@Composable
fun ProductCard(
    product: Product,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(Spacing.productCardWidth),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = if (!product.isInStock()) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        } else null,
        colors = CardDefaults.cardColors(
            containerColor = if (product.isInStock()) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(Spacing.small)
        ) {
            // Product Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Spacing.productImageHeight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Product Image",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Product Name
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = Spacing.extraSmall)
            )

            // Price and Tax Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$${CartCalculator.formatPrice(product.price)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (product.isTaxable) {
                        Text(
                            text = "+ tax",
                            style = MaterialTheme.typography.bodySmall,
                            color = TaxGray
                        )
                    }
                }
            }

            // Stock Info
            Text(
                text = "Stock: ${product.stock}",
                style = MaterialTheme.typography.bodySmall,
                color = if (product.isInStock()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(vertical = Spacing.extraSmall)
            )

            // Add to Cart Button
            Button(
                onClick = { onAddToCart(product) },
                enabled = product.isInStock(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add to cart"
                )
                Text(
                    text = if (product.isInStock()) "Add to Cart" else "Out of Stock",
                    modifier = Modifier.padding(start = Spacing.extraSmall)
                )
            }
        }
    }
}