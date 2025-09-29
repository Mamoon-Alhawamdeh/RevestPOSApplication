package com.revest.pos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.revest.pos.domain.entities.Order
import com.revest.pos.domain.entities.OrderStatus
import com.revest.pos.domain.rules.CartCalculator
import com.revest.pos.ui.theme.OfflineRed
import com.revest.pos.ui.theme.OnlineGreen
import com.revest.pos.ui.theme.PendingAmber
import com.revest.pos.ui.theme.Spacing
import com.revest.pos.ui.theme.SyncedBlue
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun OrderCard(
    order: Order,
    onViewDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = { onViewDetails(order.id) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.medium)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id.take(8)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OrderStatusBadge(status = order.status)
            }

            // Order Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.small),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${order.getTotalItems()} items",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatTimestamp(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "$${CartCalculator.formatPrice(order.total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (order.discount > 0) {
                        Text(
                            text = "Saved $${CartCalculator.formatPrice(order.discount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnlineGreen
                        )
                    }
                }
            }

            // Sync Info (for pending orders)
            if (order.status == OrderStatus.PENDING) {
                Text(
                    text = "Pending sync",
                    style = MaterialTheme.typography.bodySmall,
                    color = PendingAmber,
                    modifier = Modifier.padding(top = Spacing.small)
                )
            } else if (order.status == OrderStatus.SYNCED && order.syncedAt != null) {
                Text(
                    text = "Synced ${formatTimestamp(order.syncedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnlineGreen,
                    modifier = Modifier.padding(top = Spacing.small)
                )
            }
        }
    }
}

@Composable
private fun OrderStatusBadge(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val (icon, color, text) = when (status) {
        OrderStatus.PENDING -> Triple(Icons.Default.Timer, PendingAmber, "Pending")
        OrderStatus.SYNCED -> Triple(Icons.Default.Check, SyncedBlue, "Synced")
        OrderStatus.FAILED -> Triple(Icons.Default.Close, OfflineRed, "Failed")
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )

        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    return try {
        val instant = Instant.fromEpochMilliseconds(timestamp)
        val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        "${dateTime.monthNumber}/${dateTime.dayOfMonth} ${dateTime.hour}:${dateTime.minute.toString().padStart(2, '0')}"
    } catch (e: Exception) {
        "Unknown"
    }
}