package com.sleepledger.app.domain

import com.sleepledger.app.data.AppSettings
import com.sleepledger.app.data.SleepSession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Clean-room sleep accounting built ONLY on publicly documented sleep science
 * (sleep-debt concepts; the two-process model). It is NOT any commercial app's
 * proprietary formula, so numbers will differ from other products.
 *
 * All windows/constants below are named and adjustable on purpose.
 */
object SleepMath {

    const val DEFAULT_NEED_MIN = 8 * 60        // 8h fallback before enough history
    const val MIN_NEED_MIN = 6 * 60 + 30       // 6.5h floor
    const val MAX_NEED_MIN = 10 * 60           // 10h ceiling
    const val DEBT_WINDOW_NIGHTS = 14          // rolling window
    const val RECENCY_DECAY = 0.9              // newer nights weigh more
    const val GOOD_DEBT_HOURS = 5.0            // "keep debt under this" guidance
    const val CAFFEINE_LEAD_MIN = 8 * 60       // caffeine cutoff lead time

    // ---- daily aggregation ------------------------------------------------

    /** Total sleep minutes per local calendar day, keyed by the day the sleep ENDED. */
    fun dailyTotalsMinutes(sessions: List<SleepSession>, zone: ZoneId): Map<LocalDate, Int> {
        val map = HashMap<LocalDate, Int>()
        for (s in sessions) {
            val date = Instant.ofEpochMilli(s.endMillis).atZone(zone).toLocalDate()
            map[date] = (map[date] ?: 0) + s.durationMinutes
        }
        return map
    }

    /** Most recent main (non-nap) session, or null. */
    fun lastMainSleep(sessions: List<SleepSession>): SleepSession? =
        sessions.filter { !it.isNap }.maxByOrNull { it.endMillis }

    // ---- sleep need -------------------------------------------------------

    /**
     * Estimate personal sleep need from up to 30 recent nights, taking a high
     * percentile of nightly durations. Rationale: on unrestricted nights people
     * drift toward their true need, so the upper end approximates it.
     */
    fun estimateSleepNeedMinutes(sessions: List<SleepSession>, zone: ZoneId): Int {
        val durations = sessions.asSequence()
            .filter { !it.isNap }
            .groupBy { Instant.ofEpochMilli(it.endMillis).atZone(zone).toLocalDate() }
            .map { (_, list) -> list.maxOf { it.durationMinutes } }
            .sorted()
            .toList()
        if (durations.size < 7) return DEFAULT_NEED_MIN
        val recent = durations.takeLast(30)
        val idx = ((recent.size - 1) * 0.75).roundToInt().coerceIn(0, recent.size - 1)
        return recent[idx].coerceIn(MIN_NEED_MIN, MAX_NEED_MIN)
    }

    fun effectiveNeedMinutes(sessions: List<SleepSession>, settings: AppSettings, zone: ZoneId): Int =
        settings.sleepNeedOverrideMinutes ?: estimateSleepNeedMinutes(sessions, zone)

    fun isNeedManual(settings: AppSettings): Boolean = settings.sleepNeedOverrideMinutes != null

    // ---- sleep debt -------------------------------------------------------

    /**
     * Rolling, recency-weighted sleep debt in minutes. Each night contributes
     * (need - slept) scaled by decay^age. Surplus nights push the total down;
     * the result is floored at 0 (no "negative debt").
     */
    fun sleepDebtMinutes(sessions: List<SleepSession>, needMin: Int, today: LocalDate, zone: ZoneId): Int {
        val totals = dailyTotalsMinutes(sessions, zone)
        var debt = 0.0
        for (n in 0 until DEBT_WINDOW_NIGHTS) {
            val total = totals[today.minusDays(n.toLong())] ?: continue
            val weight = Math.pow(RECENCY_DECAY, n.toDouble())
            debt += weight * (needMin - total)
        }
        return debt.coerceAtLeast(0.0).roundToInt()
    }

    // ---- circadian helpers ------------------------------------------------

    /**
     * Habitual bedtime (minutes since midnight) as a circular mean over the last
     * seven nights, so late-night vs past-midnight bedtimes average correctly.
     */
    fun typicalBedtimeMinutes(sessions: List<SleepSession>, zone: ZoneId): Int? {
        val beds = sessions.asSequence()
            .filter { !it.isNap }
            .sortedByDescending { it.startMillis }
            .take(7)
            .map {
                val t = Instant.ofEpochMilli(it.startMillis).atZone(zone).toLocalTime()
                t.hour * 60 + t.minute
            }
            .toList()
        if (beds.isEmpty()) return null
        var sinSum = 0.0
        var cosSum = 0.0
        for (m in beds) {
            val a = 2 * Math.PI * m / 1440.0
            sinSum += sin(a)
            cosSum += cos(a)
        }
        val angle = atan2(sinSum, cosSum)
        var minutes = Math.round(angle / (2 * Math.PI) * 1440.0).toInt()
        minutes = ((minutes % 1440) + 1440) % 1440
        return minutes
    }

    /**
     * "Melatonin window": a wind-down window starting ~2h before habitual bedtime.
     * Timing is anchored to habitual sleep onset (a common proxy for DLMO).
     */
    fun melatoninWindow(sessions: List<SleepSession>, zone: ZoneId): IntRange {
        val bed = typicalBedtimeMinutes(sessions, zone) ?: (23 * 60)
        val start = ((bed - 120) % 1440 + 1440) % 1440
        return start until bed
    }

    /**
     * Recommended bedtime to fully meet sleep need given the target wake time:
     * bedtime = targetWake - need.
     */
    fun recommendedBedtimeMinutes(needMin: Int, settings: AppSettings): Int =
        ((settings.targetWakeMinutes - needMin) % 1440 + 1440) % 1440

    fun caffeineCutoffMinutes(recommendedBedtime: Int): Int =
        ((recommendedBedtime - CAFFEINE_LEAD_MIN) % 1440 + 1440) % 1440

    /** Hours since the last main wake (0 if none / currently within 24h). */
    fun hoursAwake(sessions: List<SleepSession>, nowMillis: Long): Double {
        val last = lastMainSleep(sessions) ?: return 8.0
        val awakeMin = (nowMillis - last.endMillis) / 60_000.0
        return (awakeMin.coerceIn(0.0, 24.0 * 60.0)) / 60.0
    }

    // ---- status labels ----------------------------------------------------

    fun debtLabel(debtMinutes: Int): String = when {
        debtMinutes <= 60 -> "Rested"
        debtMinutes <= (GOOD_DEBT_HOURS * 60).toInt() -> "Low"
        debtMinutes <= (GOOD_DEBT_HOURS * 60 * 1.6).toInt() -> "Moderate"
        else -> "High"
    }
}
