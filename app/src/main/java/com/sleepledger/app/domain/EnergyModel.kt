package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.Instant
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * The three-process model of alertness (TPMA), reduced to its two-process core: **A = S + C**
 * (D-036, D-037).
 *
 *  - S — homeostatic alertness level ([Homeostat]): high after sleep, easing while awake.
 *  - C — circadian alertness: a plain **24 h cosine** (acrophase [C_ACROPHASE]).
 *
 * **Process W (sleep inertia) is not applied** (D-036). A is an alertness scale (higher = more
 * alert), so layering a decaying *positive* term spuriously peaked alertness at waking; the app's
 * cited source (Ingre et al. 2014) could not validate W. If reinstated it must *reduce* alertness.
 *
 * **The 12 h harmonic is not applied** (D-037). Ingre et al. (2014) found the 12 h ultradian term
 * (U) was needed only to patch misfit in the *default-phase* C, and that it "dropped out" under a
 * phase-adjusted C — "questioning the validity of a 12 h-ultradian component." SCIENCE_PLAN §2.2a
 * pre-committed to drop the harmonic if it added nothing over C. So the post-lunch dip is **not
 * separately modelled** here; C carries only the 24 h fundamental.
 *
 * The alertness sum is mapped to a 0..100 **energy index**, shown only as a coarse band (D-034).
 * Constants are Åkerstedt/Ingre values (D-033) except where tagged [design].
 */
object EnergyModel {

    // Circadian: C = C_AMP·cos((t - p)·2π/24)
    const val C_AMP = 2.5          // amplitude                [verified]
    const val C_ACROPHASE = 16.8   // default acrophase, hours [verified]

    // Index transform: clamp((A - INDEX_MIN_A) / INDEX_SPAN · 100, 0, 100)  [design]
    const val INDEX_MIN_A = 1.0
    const val INDEX_SPAN = 20.0

    /** Circadian acrophase for a [Chronotype]: the default [C_ACROPHASE] shifted by its offset. */
    fun acrophaseFor(chronotype: Chronotype): Double = C_ACROPHASE + chronotype.shiftHours

    /** Circadian alertness C at [hourFraction] (0..24, may be fractional). One peak per day. */
    fun circadian(hourFraction: Double, acrophase: Double = C_ACROPHASE): Double =
        C_AMP * cos((hourFraction - acrophase) * 2 * PI / 24.0)

    /** Alertness A = S + C. */
    fun alertness(s: Double, hourFraction: Double, acrophase: Double = C_ACROPHASE): Double =
        s + circadian(hourFraction, acrophase)

    /** Map an alertness value to the 0..100 energy index. */
    fun index(a: Double): Int =
        (((a - INDEX_MIN_A) / INDEX_SPAN) * 100.0).coerceIn(0.0, 100.0).roundToInt()

    /** Coarse, non-graded band for the index. Neutral words only (G2/G3). */
    fun energyBand(index: Int): String = when {
        index <= 33 -> "Lower"
        index <= 66 -> "Steady"
        else -> "Higher"
    }

    /**
     * The energy index at [nowMillis] with its coarse band and an honesty flag (D-034, D-038).
     * [Reading.estimated] is true when there is no recent logged night to anchor the value
     * (no history, or an un-logged gap longer than [Homeostat.MAX_RELIABLE_WAKE_HOURS]).
     */
    data class Reading(val index: Int, val band: String, val estimated: Boolean)

    fun readingAt(
        sessions: List<SleepSession>,
        nowMillis: Long,
        zone: ZoneId,
        chronotype: Chronotype = Chronotype.INTERMEDIATE,
    ): Reading {
        val lt = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalTime()
        val snap = Homeostat.snapshotAt(sessions, nowMillis)
        val idx = index(alertness(snap.s, lt.hour + lt.minute / 60.0, acrophaseFor(chronotype)))
        return Reading(idx, energyBand(idx), snap.estimated)
    }

    /** The energy index right now, given logged [sessions]. */
    fun indexAt(
        sessions: List<SleepSession>,
        nowMillis: Long,
        zone: ZoneId,
        chronotype: Chronotype = Chronotype.INTERMEDIATE,
    ): Int = readingAt(sessions, nowMillis, zone, chronotype).index

    private fun indexForHour(
        sessions: List<SleepSession>,
        millis: Long,
        hourFraction: Double,
        acrophase: Double,
    ): Int {
        val snap = Homeostat.snapshotAt(sessions, millis)
        return index(alertness(snap.s, hourFraction, acrophase))
    }

    /**
     * The 24-point energy-index curve for the local day containing [nowMillis] — a *pattern*
     * (used for peak/scrubbing), not a score. Each hour recomputes S from history.
     */
    fun dayCurve(
        sessions: List<SleepSession>,
        nowMillis: Long,
        zone: ZoneId,
        chronotype: Chronotype = Chronotype.INTERMEDIATE,
    ): IntArray {
        val midnight = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val acrophase = acrophaseFor(chronotype)
        return IntArray(24) { h -> indexForHour(sessions, midnight + h * 3_600_000L, h.toDouble(), acrophase) }
    }

    fun peakHour(curve: IntArray, from: Int = 6, to: Int = 21): Int =
        (from..to).maxByOrNull { curve[it] } ?: 10
}

/**
 * A coarse, three-way **chronotype** (D-022) that phase-shifts the circadian acrophase, C, by a
 * population-typical offset. Early and Late sit ~2 h apart (Mongrain et al. 2004, *J Biol Rhythms*
 * 19(3):248-257; the exact magnitude is our design choice within that range). It is a *nudge*, not
 * a measurement — a true chronotype needs DLMO or the MEQ, so the UI carries that caveat.
 */
enum class Chronotype(val label: String, val shiftHours: Double) {
    EARLY("Early", -1.0),
    INTERMEDIATE("Intermediate", 0.0),
    LATE("Late", 1.0),
}
