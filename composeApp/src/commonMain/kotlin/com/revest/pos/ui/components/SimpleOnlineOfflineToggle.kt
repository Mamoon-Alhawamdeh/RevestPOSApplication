package com.revest.pos.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SimpleOnlineOfflineToggle(
    isOnline: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Default.Check else Icons.Default.Close,
            contentDescription = if (isOnline) "Online" else "Offline",
            tint = if (isOnline) Color.Green else Color.Red,
            modifier = Modifier.size(16.dp)
        )

        Text(
            text = if (isOnline) "Online" else "Offline",
            style = MaterialTheme.typography.labelMedium,
            color = if (isOnline) Color.Green else Color.Red
        )

        Switch(
            checked = isOnline,
            onCheckedChange = onToggle,
            modifier = Modifier.size(width = 40.dp, height = 24.dp)
        )
    }
}