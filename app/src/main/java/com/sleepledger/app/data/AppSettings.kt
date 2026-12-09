package com.sleepledger.app.data

import com.sleepledger.app.domain.Chronotype

data class AppSettings(
    /** Manual sleep-need override in minutes; null = auto-estimate from history. */
    val sleepNeedOverrideMinutes: Int? = null,
    /** Target wake time as minutes since local midnight (e.g. 7:00 = 420). */
    val targetWakeMinutes: Int = 7 * 60,
    /** Coarse body-clock setting; phase-shifts the circadian acrophase by ±1 h (D-022). */
    val chronotype: Chronotype = Chronotype.INTERMEDIATE,
)
