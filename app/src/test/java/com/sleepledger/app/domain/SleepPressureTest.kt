package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks Process S of the TPMA (SCIENCE_PLAN §2.1, D-021/D-029/D-035): S decays while awake
 * (SA -> L) and recovers while asleep (SR -> ha), and is recomputed from history with no
 * persisted state.
 */
class SleepPressureTest {

    private val zone = ZoneId.of("UTC")

    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun overnight(wakeDate: LocalDate, bedHour: Int, wakeHour: Int, id: Long = 1): SleepSession {
        val wake = at(wakeDate, wakeHour)
        val durationMin = ((((wakeHour - bedHour) % 24) + 24) % 24) * 60
        return SleepSession(id, wake - durationMin * 60_000L, wake)
    }

    @Test fun whileAwake_startsAtSaAndDecaysTowardL() {
        assertEquals(SleepPressure.SA, SleepPressure.whileAwake(0.0), 1e-9)
        // 10 h awake: 2.4 + (14 - 2.4)·e^(-0.353) ≈ 10.55
        assertEquals(10.55, SleepPressure.whileAwake(10.0), 0.01)
        assertTrue(SleepPressure.whileAwake(20.0) < SleepPressure.whileAwake(10.0))
        assertTrue(SleepPressure.whileAwake(1000.0) >= SleepPressure.L)
    }

    @Test fun whileAsleep_startsAtSrAndRecoversTowardHa() {
        assertEquals(SleepPressure.SR, SleepPressure.whileAsleep(0.0), 1e-9)
        // 8 h asleep: 14.3 - (14.3 - 7.96)·e^(-3.048) ≈ 14.0
        assertEquals(14.0, SleepPressure.whileAsleep(8.0), 0.01)
        assertTrue(SleepPressure.whileAsleep(4.0) > SleepPressure.whileAsleep(1.0))
        assertTrue(SleepPressure.whileAsleep(1000.0) <= SleepPressure.HA)
    }

    @Test fun snapshotAt_usesWakeBranchAfterTheLastWake() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // wake 07:00
        assertEquals(SleepPressure.SA, SleepPressure.snapshotAt(listOf(s), at(d, 7)).s, 1e-9)
        val at17 = SleepPressure.snapshotAt(listOf(s), at(d, 17))
        assertEquals(10.55, at17.s, 0.01)
        assertEquals(10.0, at17.hoursSinceWake!!, 1e-9)
    }

    @Test fun snapshotAt_usesSleepBranchInsideASleep() {
        val d = LocalDate.of(2026, 1, 10)
        val s = overnight(d, 23, 7) // asleep 23:00 -> 07:00
        val snap = SleepPressure.snapshotAt(listOf(s), at(d, 4)) // 5 h into sleep
        assertEquals(13.36, snap.s, 0.02)
        assertEquals(null, snap.hoursSinceWake)
    }

    @Test fun snapshotAt_noHistoryReturnsSr() {
        val snap = SleepPressure.snapshotAt(emptyList(), at(LocalDate.of(2026, 1, 10), 12))
        assertEquals(SleepPressure.SR, snap.s, 1e-9)
        assertEquals(null, snap.hoursSinceWake)
    }
}
