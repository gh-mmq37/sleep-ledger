package com.sleepledger.app.domain

import kotlin.math.roundToInt

/**
 * Approximate "Energy Potential" (0..100) using a simplified two-process model:
 *   - Process S: homeostatic sleep pressure that grows with time awake.
 *   - Process C: ~24h circadian alertness with an early-morning trough,
 *     a post-lunch dip and a late-afternoon peak.
 *   - A sleep-debt penalty that lowers overall energy and damps the peaks.
 *
 * The circadian template is a fixed qualitative curve (published alertness
 * patterns), not a proprietary learned model. Constants are illustrative.
 */
object EnergyModel {

    // Relative alertness by hour of day (index 0..23), range 0..1.
    private val CIRCADIAN = doubleArrayOf(
        0.30, 0.22, 0.15, 0.10, 0.12, 0.20, 0.35, 0.55,
        0.75, 0.88, 0.95, 0.90, 0.78, 0.62, 0.58, 0.66,
        0.78, 0.85, 0.82, 0.72, 0.60, 0.50, 0.42, 0.35,
    )

    fun energy(hourFraction: Double, hoursAwake: Double, debtHours: Double): Int {
        val h = ((hourFraction % 24.0) + 24.0) % 24.0
        val i = h.toInt() % 24
        val j = (i + 1) % 24
        val t = h - i
        val c = CIRCADIAN[i] * (1 - t) + CIRCADIAN[j] * t
        val base = 30.0 + 70.0 * c
        val homeostatic = 25.0 * (hoursAwake / 16.0).coerceIn(0.0, 1.0)
        val debtPenalty = 30.0 * (debtHours / 10.0).coerceIn(0.0, 1.0)
        return (base - homeostatic - debtPenalty).coerceIn(0.0, 100.0).roundToInt()
    }

    /** The 0..23 hourly curve for today, treating the day's wake time as fixed. */
    fun dayCurve(hoursAwakeNow: Double, nowHourFraction: Double, debtHours: Double): IntArray {
        // Approximate wake time-of-day = now - hoursAwake (mod 24).
        val wakeTod = ((nowHourFraction - hoursAwakeNow) % 24.0 + 24.0) % 24.0
        return IntArray(24) { hour ->
            // Hours before today's wake happen while asleep: no homeostatic build-up,
            // so the early morning shows only the circadian shape (Process C).
            val awake = if (hour.toDouble() < wakeTod) 0.0 else hour.toDouble() - wakeTod
            energy(hour.toDouble(), awake, debtHours)
        }
    }

    /** Coarse, non-graded band for the 0..100 index. Neutral words only (guardrails G2/G3). */
    fun energyBand(index: Int): String = when {
        index <= 33 -> "Lower"
        index <= 66 -> "Steady"
        else -> "Higher"
    }

    fun peakHour(curve: IntArray, from: Int = 6, to: Int = 21): Int =
        (from..to).maxByOrNull { curve[it] } ?: 10

    fun dipHour(curve: IntArray, from: Int = 11, to: Int = 17): Int =
        (from..to).minByOrNull { curve[it] } ?: 14
}
