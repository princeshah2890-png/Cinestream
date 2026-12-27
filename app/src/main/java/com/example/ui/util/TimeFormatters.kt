package com.example.ui.util

import java.util.Locale

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun formatRemainingLabel(positionMs: Long, durationMs: Long): String {
    val remMs = (durationMs - positionMs).coerceAtLeast(0L)
    val mins = (remMs / 60_000L).toInt()
    val secs = ((remMs % 60_000L) / 1000L).toInt()
    return when {
        mins >= 60 -> "${mins / 60}h ${mins % 60}m left"
        mins > 0 -> "${mins}m left"
        secs > 0 -> "${secs}s left"
        else -> "Finishing"
    }
}
