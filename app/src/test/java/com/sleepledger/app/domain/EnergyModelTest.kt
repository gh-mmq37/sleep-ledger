package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for the three-process model (TPMA) energy index, reduced to A = S + C (D-036, D-037). */
class EnergyModelTest {

    private val zone = ZoneId.of("UTC")

    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun overnight(wakeDate: LocalDate, bedHour: Int, wakeHour: Int, id: Long = 1): SleepSession {
        val wake = at(wakeDate, wakeHour)
        val durationMin = ((((wakeHour - bedHour) % 24) + 24) % 24) * 60
        return SleepSession(id, wake - durationMin * 60_000L, wake)
    }

    @Test fun index_isBoundedForAllHours() {
        for (h in 0..23) {
            val a = EnergyModel.alertness(Homeostat.SA, h.toDouble())
            assertTrue("hour $h produced ${EnergyModel.index(a)}", EnergyModel.index(a) in 0..100)
        }
    }

    @Test fun alertness_isSPlusC() {
        assertEquals(
            Homeostat.SA + EnergyModel.circadian(10.0),
            EnergyModel.alertness(Homeostat.SA, 10.0),
            1e-9,
        )
    }

    @Test fun index_mapsAnchorsToEndpointsAndClamps() {
        assertEquals(0, EnergyModel.index(EnergyModel.INDEX_MIN_A))
        assertEquals(50, EnergyModel.index(EnergyModel.INDEX_MIN_A + EnergyModel.INDEX_SPAN / 2))
        assertEquals(100, EnergyModel.index(EnergyModel.INDEX_MIN_A + EnergyModel.INDEX_SPAN))
        assertEquals(0, EnergyModel.index(-5.0))
        assertEquals(100, EnergyModel.index(99.0))
    }

    @Test fun circadian_isPeakAtAcrophaseAndLowerOpposite() {
        assertEquals(EnergyModel.C_AMP, EnergyModel.circadian(EnergyModel.C_ACROPHASE), 1e-9)
        assertTrue(
            EnergyModel.circadian(EnergyModel.C_ACROPHASE) >
                EnergyModel.circadian(EnergyModel.C_ACROPHASE + 12),
        )
    }

    /**
     * D-037: C is a plain 24 h cosine — the 12 h harmonic is gone. Locks that C has exactly one
     * daily peak (== amplitude at the acrophase) and matches the pure-cosine formula.
     */
    @Test fun circadian_isPure24hCosine() {
        for (h in listOf(0.0, 6.0, 9.0, 12.0, 18.0, 23.0)) {
            val expected = EnergyModel.C_AMP *
                Math.cos((h - EnergyModel.C_ACROPHASE) * 2 * Math.PI / 24.0)
            assertEquals("hour $h", expected, EnergyModel.circadian(h), 1e-9)
        }
    }

    @Test fun dayCurve_has24PointsInRange() {
        val d = LocalDate.of(2026, 1, 10)
        val curve = EnergyModel.dayCurve(listOf(overnight(d, 23, 7)), at(d, 10), zone)
        assertEquals(24, curve.size)
        assertTrue(curve.all { it in 0..100 })
    }

    @Test fun peakHourStaysInSensibleWindow() {
        val d = LocalDate.of(2026, 1, 10)
        val curve = EnergyModel.dayCurve(listOf(overnight(d, 23, 7)), at(d, 12), zone)
        assertTrue(EnergyModel.peakHour(curve) in 6..21)
    }

    /**
     * Shape test for D-036. With process W *added* to an alertness scale the day's peak sat on the
     * wake hour; with W gone, waking must not be the high point and alertness keeps rising after.
     */
    @Test fun dayCurve_doesNotPeakAtWaking() {
        val d = LocalDate.of(2026, 1, 10)
        val curve = EnergyModel.dayCurve(listOf(overnight(d, 23, 7)), at(d, 12), zone)
        assertTrue("waking (07:00) must not be the day's peak", curve[7] < curve.max())
        assertTrue("the peak should fall after waking", EnergyModel.peakHour(curve) > 7)
    }

    @Test fun energyBand_isNeutralAndOrdered() {
        assertEquals("Lower", EnergyModel.energyBand(0))
        assertEquals("Lower", EnergyModel.energyBand(33))
        assertEquals("Steady", EnergyModel.energyBand(34))
        assertEquals("Steady", EnergyModel.energyBand(66))
        assertEquals("Higher", EnergyModel.energyBand(67))
        assertEquals("Higher", EnergyModel.energyBand(100))
    }

    @Test fun chronotypeShiftsAcrophaseByOneHour() {
        assertEquals(EnergyModel.C_ACROPHASE - 1.0, EnergyModel.acrophaseFor(Chronotype.EARLY), 1e-9)
        assertEquals(EnergyModel.C_ACROPHASE, EnergyModel.acrophaseFor(Chronotype.INTERMEDIATE), 1e-9)
        assertEquals(EnergyModel.C_ACROPHASE + 1.0, EnergyModel.acrophaseFor(Chronotype.LATE), 1e-9)
    }

    @Test fun chronotypeMovesTheCircadianPeakInStep() {
        fun peakOf(acrophase: Double): Int =
            (0..23).maxByOrNull { EnergyModel.circadian(it.toDouble(), acrophase) }!!
        val inter = peakOf(EnergyModel.acrophaseFor(Chronotype.INTERMEDIATE))
        assertEquals(inter - 1, peakOf(EnergyModel.acrophaseFor(Chronotype.EARLY)))
        assertEquals(inter + 1, peakOf(EnergyModel.acrophaseFor(Chronotype.LATE)))
    }

    @Test fun chronotypeIsThreeWayWithTwoHourSpread() {
        assertEquals(3, Chronotype.values().size)
        assertEquals(listOf("Early", "Intermediate", "Late"), Chronotype.values().map { it.label })
        assertEquals(2.0, Chronotype.LATE.shiftHours - Chronotype.EARLY.shiftHours, 1e-9)
    }

    @Test fun readingAt_flagsEstimatedWithNoHistory() {
        val r = EnergyModel.readingAt(emptyList(), 0L, zone)
        assertTrue(r.estimated)
        assertEquals(EnergyModel.energyBand(r.index), r.band)
    }

    @Test fun readingAt_notEstimatedJustAfterALoggedWake() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // wake 07:00
        val r = EnergyModel.readingAt(listOf(s), at(d, 9), zone)
        assertEquals(false, r.estimated)
    }
}
