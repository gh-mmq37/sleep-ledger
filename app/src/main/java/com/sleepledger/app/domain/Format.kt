package com.sleepledger.app.domain

fun formatDuration(minutes: Int): String {
    val m = minutes.coerceAtLeast(0)
    val h = m / 60
    val rem = m % 60
    return when {
        h == 0 -> "${rem}m"
        rem == 0 -> "${h}h"
        else -> "${h}h ${rem}m"
    }
}

fun formatHours(hours: Double): String = formatDuration((hours * 60).toInt())

fun formatClock(minutesSinceMidnight: Int): String {
    val m = ((minutesSinceMidnight % 1440) + 1440) % 1440
    val h = m / 60
    val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = when {
        h == 0 -> 12
        h > 12 -> h - 12
        else -> h
    }
    return "%d:%02d %s".format(h12, mm, ampm)
}
