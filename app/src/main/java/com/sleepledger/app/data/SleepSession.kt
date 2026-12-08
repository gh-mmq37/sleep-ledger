package com.sleepledger.app.data

/** One sleep interval (main night sleep or a nap). Times are epoch milliseconds. */
data class SleepSession(
    val id: Long,
    val startMillis: Long,
    val endMillis: Long,
    val isNap: Boolean = false,
) {
    val durationMinutes: Int
        get() = ((endMillis - startMillis) / 60_000L).toInt().coerceAtLeast(0)

    val durationHours: Double
        get() = durationMinutes / 60.0
}
