package com.sleepledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests for the 0..100 two-process energy model. */
class EnergyModelTest {

    @Test fun energy_isBoundedForAllHours() {
        for (h in 0..23) {
            val v = EnergyModel.energy(h.toDouble(), hoursAwake = 10.0, debtHours = 5.0)
            assertTrue("hour $h produced $v", v in 0..100)
        }
    }

    @Test fun energy_decreasesWithSleepDebt() {
        val rested = EnergyModel.energy(10.0, hoursAwake = 2.0, debtHours = 0.0)
        val indebted = EnergyModel.energy(10.0, hoursAwake = 2.0, debtHours = 8.0)
        assertTrue("debt should lower energy ($indebted !< $rested)", indebted < rested)
    }

    @Test fun energy_earlyMorningIsLowerThanLateMorning() {
        // Same conditions, circadian trough (~04:00) vs peak (~10:00).
        val trough = EnergyModel.energy(4.0, hoursAwake = 4.0, debtHours = 0.0)
        val peak = EnergyModel.energy(10.0, hoursAwake = 4.0, debtHours = 0.0)
        assertTrue("04:00 ($trough) should be below 10:00 ($peak)", trough < peak)
    }

    @Test fun dayCurve_has24PointsInRange() {
        val curve = EnergyModel.dayCurve(hoursAwakeNow = 3.0, nowHourFraction = 10.0, debtHours = 2.0)
        assertEquals(24, curve.size)
        assertTrue(curve.all { it in 0..100 })
    }

    @Test fun dayCurve_hoursBeforeWakeAreNotPenalisedAsFullyAwake() {
        // Woke at 08:00 -> hours 00:00-07:00 are before wake and should NOT carry a full
        // "hours awake" homeostatic penalty (regression guard for the earlier bug).
        val curve = EnergyModel.dayCurve(hoursAwakeNow = 2.0, nowHourFraction = 10.0, debtHours = 0.0)
        val preWake = curve[4]
        val sameCircadianNoPenalty = EnergyModel.energy(4.0, hoursAwake = 0.0, debtHours = 0.0)
        assertEquals(sameCircadianNoPenalty, preWake)
    }

    @Test fun peakAndDipStayInSensibleWindows() {
        val curve = EnergyModel.dayCurve(hoursAwakeNow = 4.0, nowHourFraction = 12.0, debtHours = 1.0)
        assertTrue(EnergyModel.peakHour(curve) in 6..21)
        assertTrue(EnergyModel.dipHour(curve) in 11..17)
    }

    @Test fun energyBand_isNeutralAndOrdered() {
        assertEquals("Lower", EnergyModel.energyBand(0))
        assertEquals("Lower", EnergyModel.energyBand(33))
        assertEquals("Steady", EnergyModel.energyBand(34))
        assertEquals("Steady", EnergyModel.energyBand(66))
        assertEquals("Higher", EnergyModel.energyBand(67))
        assertEquals("Higher", EnergyModel.energyBand(100))
    }
}
