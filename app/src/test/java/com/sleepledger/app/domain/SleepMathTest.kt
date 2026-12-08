package com.sleepledger.app.domain

import com.sleepledger.app.data.AppSettings
import com.sleepledger.app.data.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the pure sleep math. These lock the documented behaviour in
 * docs/SCIENCE.md so future changes can't silently regress the model.
 */
class SleepMathTest {

    private val zone = ZoneId.of("UTC")

    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    /**
     * A main sleep that ended on [wakeDate] at [wakeHour]. Bedtime is [bedHour] on the same
     * day when [bedHour] <= [wakeHour] (a short / early-morning sleep), otherwise the previous
     * evening — mirroring how SessionFactory.buildSessionOnDate lays out a night.
     */
    private fun overnight(wakeDate: LocalDate, bedHour: Int, wakeHour: Int, id: Long = 1): SleepSession {
        val wake = at(wakeDate, wakeHour)
        val durationMin = ((((wakeHour - bedHour) % 24) + 24) % 24) * 60
        return SleepSession(id, wake - durationMin * 60_000L, wake)
    }

    // ---- daily aggregation ----------------------------------------------

    @Test fun dailyTotals_keysByWakeDate() {
        val d = LocalDate.of(2026, 1, 10)
        val totals = SleepMath.dailyTotalsMinutes(listOf(overnight(d, 23, 7)), zone)
        assertEquals(480, totals[d])
    }

    @Test fun dailyTotals_sumsMultipleSessionsOnSameDay() {
        val d = LocalDate.of(2026, 1, 10)
        val night = overnight(d, 23, 6, id = 1)              // 420 min
        val nap = SleepSession(2, at(d, 13), at(d, 14))       // 60 min, same end day
        val totals = SleepMath.dailyTotalsMinutes(listOf(night, nap), zone)
        assertEquals(480, totals[d])
    }

    // ---- sleep need ------------------------------------------------------

    @Test fun estimateNeed_defaultsWhenTooFewNights() {
        val sessions = (1..6).map { overnight(LocalDate.of(2026, 1, it), 23, 7, id = it.toLong()) }
        assertEquals(SleepMath.DEFAULT_NEED_MIN, SleepMath.estimateSleepNeedMinutes(sessions, zone))
    }

    @Test fun estimateNeed_sevenNightsAtEightHours() {
        val sessions = (1..7).map { overnight(LocalDate.of(2026, 1, it), 23, 7, id = it.toLong()) }
        assertEquals(480, SleepMath.estimateSleepNeedMinutes(sessions, zone))
    }

    @Test fun estimateNeed_isClamped() {
        // 12h nights -> 75th percentile would exceed the 10h ceiling.
        val sessions = (1..7).map { overnight(LocalDate.of(2026, 1, it), 19, 7, id = it.toLong()) }
        assertEquals(SleepMath.MAX_NEED_MIN, SleepMath.estimateSleepNeedMinutes(sessions, zone))
    }

    @Test fun effectiveNeed_manualOverrideWins() {
        val settings = AppSettings(sleepNeedOverrideMinutes = 450)
        assertEquals(450, SleepMath.effectiveNeedMinutes(emptyList(), settings, zone))
    }

    // ---- sleep debt ------------------------------------------------------

    @Test fun debt_isZeroWithNoHistory() {
        assertEquals(0, SleepMath.sleepDebtMinutes(emptyList(), 480, LocalDate.of(2026, 1, 10), zone))
    }

    @Test fun debt_countsShortNight() {
        val today = LocalDate.of(2026, 1, 10)
        val short = overnight(today, 1, 7) // 6h vs 8h need -> 120 min today (weight 1.0)
        assertEquals(120, SleepMath.sleepDebtMinutes(listOf(short), 480, today, zone))
    }

    @Test fun debt_floorsAtZeroOnSurplus() {
        val today = LocalDate.of(2026, 1, 10)
        val long = overnight(today, 21, 7) // 10h vs 8h need -> surplus, floored at 0
        assertEquals(0, SleepMath.sleepDebtMinutes(listOf(long), 480, today, zone))
    }

    @Test fun debt_isRecencyWeighted() {
        val today = LocalDate.of(2026, 1, 10)
        // 6h tonight (weight 1.0 -> 120) and 6h ten nights ago (0.9^10 -> ~42). Total ~162.
        val recent = overnight(today, 1, 7, id = 1)
        val old = overnight(today.minusDays(10), 1, 7, id = 2)
        val debt = SleepMath.sleepDebtMinutes(listOf(recent, old), 480, today, zone)
        assertEquals(162.0, debt.toDouble(), 2.0)
    }

    // ---- circadian helpers ----------------------------------------------

    @Test fun typicalBedtime_handlesMidnightWrap() {
        val d = LocalDate.of(2026, 1, 10)
        val a = SleepSession(1, at(d.minusDays(1), 23, 30), at(d, 7)) // bed 23:30
        val b = SleepSession(2, at(d, 0, 30), at(d, 8))               // bed 00:30
        val mean = SleepMath.typicalBedtimeMinutes(listOf(a, b), zone)!!
        assertTrue("mean should sit near midnight, was $mean", mean <= 2 || mean >= 1438)
    }

    @Test fun melatoninWindow_isTwoHoursBeforeHabitualBedtime() {
        val window = SleepMath.melatoninWindow(emptyList(), zone) // default 23:00
        assertEquals(21 * 60, window.first)
        assertEquals(23 * 60 - 1, window.last)
    }

    @Test fun recommendedBedtime_andCaffeineCutoff() {
        val settings = AppSettings(targetWakeMinutes = 7 * 60)
        val bed = SleepMath.recommendedBedtimeMinutes(480, settings)
        assertEquals(23 * 60, bed)                       // 07:00 - 8h = 23:00
        assertEquals(15 * 60, SleepMath.caffeineCutoffMinutes(bed)) // 8h before 23:00
    }

    // ---- labels ----------------------------------------------------------

    @Test fun debtLabel_thresholds() {
        assertEquals("Rested", SleepMath.debtLabel(0))
        assertEquals("Rested", SleepMath.debtLabel(60))
        assertEquals("Low", SleepMath.debtLabel(61))
        assertEquals("Low", SleepMath.debtLabel(300))
        assertEquals("Moderate", SleepMath.debtLabel(301))
        assertEquals("Moderate", SleepMath.debtLabel(480))
        assertEquals("High", SleepMath.debtLabel(481))
    }
}
