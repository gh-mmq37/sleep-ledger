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

    /**
     * Longest wake period treated as a single *logged* wake episode, in hours (design choice
     * [design]; D-038). Ordinary waking days top out around here; beyond it an un-logged sleep is
     * assumed and the continuous-wake decay is no longer trusted.
     */
    const val MAX_RELIABLE_WAKE_HOURS = 20.0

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

    /**
     * S plus, when awake, the hours elapsed since waking ([hoursSinceWake] is null while asleep).
     * [estimated] is true when the value is **not anchored to a recent logged sleep** — either no
     * history at all, or a wake gap longer than [MAX_RELIABLE_WAKE_HOURS] (an un-logged night).
     * A derived display flag, never persisted (D-035, D-038).
     */
    data class Snapshot(val s: Double, val hoursSinceWake: Double?, val estimated: Boolean = false)

    /**
     * S at [nowMillis], replayed from [sessions] (D-035). With no history, returns [SR] flagged
     * estimated. Naps are ignored. If [nowMillis] falls inside the latest main sleep the sleep
     * branch is used; otherwise the wake branch runs from the last wake.
     *
     * **Un-logged gaps (D-038).** A wake period longer than [MAX_RELIABLE_WAKE_HOURS] is treated
     * as implausible — an un-logged sleep probably occurred — so S is carried at that cap instead
     * of decaying toward [L], and the reading is flagged [Snapshot.estimated]. This removes the
     * bias that otherwise made a forgotten log look like exhaustion.
     */
    fun snapshotAt(sessions: List<SleepSession>, nowMillis: Long): Snapshot {
        val last = sessions.asSequence()
            .filter { !it.isNap && it.startMillis <= nowMillis }
            .maxByOrNull { it.startMillis }
            ?: return Snapshot(SR, null, estimated = true)
        return if (nowMillis < last.endMillis) {
            Snapshot(whileAsleep((nowMillis - last.startMillis) / MILLIS_PER_HOUR), null)
        } else {
            val h = (nowMillis - last.endMillis) / MILLIS_PER_HOUR
            val trusted = h.coerceAtMost(MAX_RELIABLE_WAKE_HOURS)
            Snapshot(whileAwake(trusted), h, estimated = h > MAX_RELIABLE_WAKE_HOURS)
        }
    }
}
