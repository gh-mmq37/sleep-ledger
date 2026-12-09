package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.Instant
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * The three-process model of alertness (TPMA): **A = S + C + W** (SCIENCE_PLAN §2; D-021).
 *
 *  - S — homeostatic sleep pressure / alertness level ([SleepPressure]); recomputed from history.
 *  - C — circadian alertness: a 24 h cosine plus a 12 h harmonic, so the mid-afternoon dip is a
 *        property of C (D-029; the standalone U process is retired).
 *  - W — sleep inertia near waking: WInit·e^(-WDecay·t).
 *
 * The alertness sum is mapped to a 0..100 **energy index** and shown only as a coarse band
 * (D-034). Constants are Åkerstedt/Ingre values (D-033) except where tagged [design].
 */
object EnergyModel {

    // Circadian: C = C_AMP·cos((t - p)·2π/24) + C12_AMP·cos((t - p)·2π/12)
    const val C_AMP = 2.5          // 24 h amplitude            [verified]
    const val C_ACROPHASE = 16.8   // default acrophase, hours  [verified]
    const val C12_AMP = 0.7        // 12 h harmonic amplitude   [design]

    // Sleep inertia: W = W_INIT·e^(-W_DECAY·t)
    const val W_INIT = 5.7         // [verified]
    const val W_DECAY = 0.65692    // [verified]

    // Index transform: clamp((A - INDEX_MIN_A) / INDEX_SPAN · 100, 0, 100)  [design]
    const val INDEX_MIN_A = 1.0
    const val INDEX_SPAN = 20.0

    /** Circadian alertness C at [hourFraction] (0..24, may be fractional). */
    fun circadian(hourFraction: Double): Double {
        val c24 = C_AMP * cos((hourFraction - C_ACROPHASE) * 2 * PI / 24.0)
        val c12 = C12_AMP * cos((hourFraction - C_ACROPHASE) * 2 * PI / 12.0)
        return c24 + c12
    }

    /** Sleep inertia W after [hoursSinceWake] hours awake (>= 0). */
    fun inertia(hoursSinceWake: Double): Double =
        W_INIT * exp(-W_DECAY * hoursSinceWake.coerceAtLeast(0.0))

    /** Alertness A = S + C + W. Pass w = 0 while asleep (inertia only applies after waking). */
    fun alertness(s: Double, hourFraction: Double, w: Double): Double =
        s + circadian(hourFraction) + w

    /** Map an alertness value to the 0..100 energy index. */
    fun index(a: Double): Int =
        (((a - INDEX_MIN_A) / INDEX_SPAN) * 100.0).coerceIn(0.0, 100.0).roundToInt()

    /** Coarse, non-graded band for the index. Neutral words only (G2/G3). */
    fun energyBand(index: Int): String = when {
        index <= 33 -> "Lower"
        index <= 66 -> "Steady"
        else -> "Higher"
    }

    /** The energy index right now, given logged [sessions]. */
    fun indexAt(sessions: List<SleepSession>, nowMillis: Long, zone: ZoneId): Int {
        val lt = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalTime()
        return indexForHour(sessions, nowMillis, lt.hour + lt.minute / 60.0)
    }

    private fun indexForHour(sessions: List<SleepSession>, millis: Long, hourFraction: Double): Int {
        val snap = SleepPressure.snapshotAt(sessions, millis)
        val w = snap.hoursSinceWake?.let { inertia(it) } ?: 0.0
        return index(alertness(snap.s, hourFraction, w))
    }

    /**
     * The 24-point energy-index curve for the local day containing [nowMillis] — a *pattern*
     * (used for peak/dip and scrubbing), not a score. Each hour recomputes S from history.
     */
    fun dayCurve(sessions: List<SleepSession>, nowMillis: Long, zone: ZoneId): IntArray {
        val midnight = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
            .atStartOfDay(zone).toInstant().toEpochMilli()
        return IntArray(24) { h -> indexForHour(sessions, midnight + h * 3_600_000L, h.toDouble()) }
    }

    fun peakHour(curve: IntArray, from: Int = 6, to: Int = 21): Int =
        (from..to).maxByOrNull { curve[it] } ?: 10

    fun dipHour(curve: IntArray, from: Int = 11, to: Int = 17): Int =
        (from..to).minByOrNull { curve[it] } ?: 14
}
