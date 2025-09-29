package com.revest.pos.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.revest.pos.ui.theme.OfflineRed
import com.revest.pos.ui.theme.OnlineGreen
import com.revest.pos.ui.theme.Spacing

@Composable
fun OnlineOfflineToggle(
    isOnline: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isOnline) OnlineGreen.copy(alpha = 0.1f) else OfflineRed.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(Spacing.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Default.Check else Icons.Default.Close,
                contentDescription = if (isOnline) "Online" else "Offline",
                tint = if (isOnline) OnlineGreen else OfflineRed
            )

            Text(
                text = if (isOnline) "Online" else "Offline",
                style = MaterialTheme.typography.labelMedium,
                color = if (isOnline) OnlineGreen else OfflineRed
            )

            Switch(
                checked = isOnline,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
fun NetworkStatusIndicator(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Default.Check else Icons.Default.Close,
            contentDescription = if (isOnline) "Online" else "Offline",
            tint = if (isOnline) OnlineGreen else OfflineRed
        )

        Text(
            text = if (isOnline) "Online" else "Offline",
            style = MaterialTheme.typography.labelMedium,
            color = if (isOnline) OnlineGreen else OfflineRed
        )
    }
}