package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the homeostatic component (Process S) of the TPMA (SCIENCE_PLAN §2.1, D-021/D-029/D-035,
 * plus D-036 for the alertness convention): S eases while awake (SA -> L) and repairs while
 * asleep (SR -> HA), and is recomputed from history with no persisted state.
 */
class HomeostatTest {

    private val zone = ZoneId.of("UTC")

    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun overnight(wakeDate: LocalDate, bedHour: Int, wakeHour: Int, id: Long = 1): SleepSession {
        val wake = at(wakeDate, wakeHour)
        val durationMin = ((((wakeHour - bedHour) % 24) + 24) % 24) * 60
        return SleepSession(id, wake - durationMin * 60_000L, wake)
    }

    @Test fun whileAwake_easesFromSaTowardL() {
        assertEquals(Homeostat.SA, Homeostat.whileAwake(0.0), 1e-9)
        // 10 h awake: 2.4 + (14 - 2.4)·e^(-0.353) ≈ 10.55
        assertEquals(10.55, Homeostat.whileAwake(10.0), 0.01)
        assertTrue(Homeostat.whileAwake(20.0) < Homeostat.whileAwake(10.0))
        assertTrue(Homeostat.whileAwake(1000.0) >= Homeostat.L)
    }

    @Test fun whileAsleep_repairsFromSrTowardHa() {
        assertEquals(Homeostat.SR, Homeostat.whileAsleep(0.0), 1e-9)
        // 8 h asleep: 14.3 - (14.3 - 7.96)·e^(-3.048) ≈ 14.0
        assertEquals(14.0, Homeostat.whileAsleep(8.0), 0.01)
        assertTrue(Homeostat.whileAsleep(4.0) > Homeostat.whileAsleep(1.0))
        assertTrue(Homeostat.whileAsleep(1000.0) <= Homeostat.HA)
    }

    @Test fun snapshotAt_usesWakeBranchAfterTheLastWake() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // wake 07:00
        assertEquals(Homeostat.SA, Homeostat.snapshotAt(listOf(s), at(d, 7)).s, 1e-9)
        val at17 = Homeostat.snapshotAt(listOf(s), at(d, 17))
        assertEquals(10.55, at17.s, 0.01)
        assertEquals(10.0, at17.hoursSinceWake!!, 1e-9)
    }

    @Test fun snapshotAt_usesSleepBranchInsideASleep() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // asleep 23:00 -> 07:00
        val snap = Homeostat.snapshotAt(listOf(s), at(d, 4)) // 5 h into sleep
        assertEquals(13.36, snap.s, 0.02)
        assertEquals(null, snap.hoursSinceWake)
    }

    @Test fun snapshotAt_noHistoryReturnsSr() {
        val snap = Homeostat.snapshotAt(emptyList(), at(LocalDate.of(2026, 1, 10), 12))
        assertEquals(Homeostat.SR, snap.s, 1e-9)
        assertEquals(null, snap.hoursSinceWake)
        assertTrue(snap.estimated)
    }

    @Test fun snapshotAt_shortWakeGapIsNotEstimated() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // wake 07:00
        val snap = Homeostat.snapshotAt(listOf(s), at(d, 20)) // 13 h awake, under the cap
        assertEquals(false, snap.estimated)
    }

    @Test fun snapshotAt_unloggedGapClampsAndFlagsEstimated() {
        val d = LocalDate.of(2026, 1, 10)
        val g = LocalDate.of(2026, 1, 12)
        val s = overnight(d, 23, 7) // last logged wake 07:00 on d
        // ~53 h later: implausible as one wake episode, so an un-logged night is assumed.
        val snap = Homeostat.snapshotAt(listOf(s), at(g, 12))
        assertTrue(snap.estimated)
        assertEquals(53.0, snap.hoursSinceWake!!, 1e-9)
        // S is carried at the reliable cap, NOT decayed toward L.
        assertEquals(Homeostat.whileAwake(Homeostat.MAX_RELIABLE_WAKE_HOURS), snap.s, 1e-9)
    }
}
