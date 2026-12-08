package com.sleepledger.app.data

data class AppSettings(
    /** Manual sleep-need override in minutes; null = auto-estimate from history. */
    val sleepNeedOverrideMinutes: Int? = null,
    /** Target wake time as minutes since local midnight (e.g. 7:00 = 420). */
    val targetWakeMinutes: Int = 7 * 60,
)
