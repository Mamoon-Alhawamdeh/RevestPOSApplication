package com.revest.pos.utils

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun Double.formatPrice(): String {
    val rounded = (this * 100).toLong() / 100.0
    val intPart = rounded.toLong()
    val fracPart = ((rounded - intPart) * 100).toLong()
    return "$intPart.${fracPart.toString().padStart(2, '0')}"
}

fun formatTimestamp(timestamp: Long): String {
    return try {
        val instant = Instant.fromEpochMilliseconds(timestamp)
        val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        val month = dateTime.month.name.take(3).lowercase()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        val day = dateTime.dayOfMonth.toString().padStart(2, '0')
        val hour = dateTime.hour.toString().padStart(2, '0')
        val minute = dateTime.minute.toString().padStart(2, '0')
        "$month $day, $hour:$minute"
    } catch (e: Exception) {
        "Unknown"
    }
}