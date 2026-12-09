package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import kotlin.math.exp

/**
 * The homeostatic component (Process S) of the three-process model of alertness (TPMA).
 *
 * **Convention (D-036).** S is a homeostatic **alertness level**. It is *high* after sleep and
 * **declines while awake** (from [SA] toward the lower asymptote [L]), recovering while asleep
 * (from [SR] toward the upper asymptote [HA]). It is therefore **not "sleep pressure"** in the
 * Borbély sense — Borbély's Process S *rises* during wakefulness; on an *alertness* scale the
 * wake-dependence runs the other way. Ingre et al. (2014) describe the homeostatic process as
 * "the decline of alertness with time awake." Constants are the Åkerstedt/Ingre values
 * (D-033; CITATIONS.md group A).
 *
 * Deterministic and stateless: S is recomputed from logged sessions on demand (D-035) and never
 * persisted. Because S resets at each sleep/wake transition, the value at any instant depends
 * only on the most recent transition.
 */
object Homeostat {

    const val MILLIS_PER_HOUR = 3_600_000.0

    // Wake branch (S eases):   S = L + (SA - L)·e^(-S_WAKE_RATE·t)      [verified]
    const val S_WAKE_RATE = 0.0353
    const val L = 2.4                 // lower asymptote
    const val SA = 14.0               // level at awakening

    // Sleep branch (S repairs): S = HA - (HA - SR)·e^(-S_SLEEP_RATE·t) [verified]
    const val S_SLEEP_RATE = 0.381
    const val HA = 14.3               // upper asymptote
    const val SR = 7.96               // level at retiring

    /** S during wakefulness; [hoursSinceWake] = hours since awakening (>= 0). Eases SA -> L. */
    fun whileAwake(hoursSinceWake: Double): Double =
        L + (SA - L) * exp(-S_WAKE_RATE * hoursSinceWake.coerceAtLeast(0.0))

    /** S during sleep; [hoursSinceSleep] = hours since sleep onset (>= 0). Repairs SR -> HA. */
    fun whileAsleep(hoursSinceSleep: Double): Double =
        HA - (HA - SR) * exp(-S_SLEEP_RATE * hoursSinceSleep.coerceAtLeast(0.0))

    /** S plus, when awake, the hours elapsed since waking ([hoursSinceWake] is null while asleep). */
    data class Snapshot(val s: Double, val hoursSinceWake: Double?)

    /**
     * S at [nowMillis], replayed from [sessions] (D-035). With no history, returns [SR].
     * Naps are ignored. If [nowMillis] falls inside the latest main sleep the sleep branch is
     * used; otherwise the wake branch runs from the last wake.
     */
    fun snapshotAt(sessions: List<SleepSession>, nowMillis: Long): Snapshot {
        val last = sessions.asSequence()
            .filter { !it.isNap && it.startMillis <= nowMillis }
            .maxByOrNull { it.startMillis }
            ?: return Snapshot(SR, null)
        return if (nowMillis < last.endMillis) {
            Snapshot(whileAsleep((nowMillis - last.startMillis) / MILLIS_PER_HOUR), null)
        } else {
            val h = (nowMillis - last.endMillis) / MILLIS_PER_HOUR
            Snapshot(whileAwake(h), h)
        }
    }
}
