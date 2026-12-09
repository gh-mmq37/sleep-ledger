package com.sleepledger.app.domain

import com.sleepledger.app.data.AppSettings
import com.sleepledger.app.data.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    // ---- need range ------------------------------------------------------

    @Test fun needRange_isBandAroundEstimate() {
        val sessions = (1..7).map { overnight(LocalDate.of(2026, 1, it), 23, 7, id = it.toLong()) }
        val r = SleepMath.needRangeMinutes(sessions, AppSettings(), zone)
        assertEquals(480 - SleepMath.NEED_BAND_HALF_WIDTH_MIN, r.lowMinutes)
        assertEquals(480 + SleepMath.NEED_BAND_HALF_WIDTH_MIN, r.highMinutes)
        assertFalse(r.manual)
    }

    @Test fun needRange_clampsToLimitsAndFlagsManual() {
        // 12h nights -> personal estimate clamps to the 10h ceiling; band must not exceed it.
        val sessions = (1..7).map { overnight(LocalDate.of(2026, 1, it), 19, 7, id = it.toLong()) }
        val r = SleepMath.needRangeMinutes(sessions, AppSettings(), zone)
        assertEquals(SleepMath.MAX_NEED_MIN, r.highMinutes)

        val manual = SleepMath.needRangeMinutes(emptyList(), AppSettings(sleepNeedOverrideMinutes = 450), zone)
        assertTrue(manual.manual)
        assertEquals(450 - SleepMath.NEED_BAND_HALF_WIDTH_MIN, manual.lowMinutes)
        assertEquals(450 + SleepMath.NEED_BAND_HALF_WIDTH_MIN, manual.highMinutes)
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
}
