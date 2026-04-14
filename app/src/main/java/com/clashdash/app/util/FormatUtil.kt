package com.clashdash.app.util

fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024) return "%.1f MB".format(mb)
    val gb = mb / 1024.0
    return "%.2f GB".format(gb)
}

fun formatSpeed(bytesPerSecond: Long): String {
    return "${formatBytes(bytesPerSecond)}/s"
}

fun formatDelay(delay: Int): String {
    return if (delay <= 0) "timeout" else "${delay}ms"
}

fun delayColor(delay: Int): Long {
    return when {
        delay <= 0 -> 0xFF9E9E9E   // gray - timeout
        delay < 200 -> 0xFF4CAF50  // green - fast
        delay < 500 -> 0xFFFF9800  // orange - medium
        else -> 0xFFF44336         // red - slow
    }
}
