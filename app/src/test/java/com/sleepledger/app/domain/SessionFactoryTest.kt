package com.sleepledger.app.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests for time parsing and session construction (cross-midnight handling). */
class SessionFactoryTest {

    private val zone = ZoneId.of("UTC")

    @Test fun parseHHMM_acceptsValidTimes() {
        assertEquals(0, parseHHMM("00:00"))
        assertEquals(420, parseHHMM("07:00"))
        assertEquals(420, parseHHMM("7:00"))
        assertEquals(1380, parseHHMM("23:00"))
    }

    @Test fun parseHHMM_rejectsInvalid() {
        assertNull(parseHHMM("24:00"))
        assertNull(parseHHMM("07:60"))
        assertNull(parseHHMM("noon"))
        assertNull(parseHHMM("7"))
    }

    @Test fun buildSessionOnDate_normalOvernight() {
        val wakeDate = LocalDate.of(2026, 1, 10)
        val s = buildSessionOnDate(wakeDate, bedTod = 23 * 60, wakeTod = 7 * 60, zone = zone, isNap = false, id = 1)
        assertEquals(480, s.durationMinutes)
        assertEquals(wakeDate.atTime(7, 0).atZone(zone).toInstant().toEpochMilli(), s.endMillis)
        assertEquals("bedtime should be the previous evening",
            wakeDate.minusDays(1).atTime(23, 0).atZone(zone).toInstant().toEpochMilli(), s.startMillis)
    }

    @Test fun buildSessionOnDate_sameDayNap() {
        val date = LocalDate.of(2026, 1, 10)
        val s = buildSessionOnDate(date, bedTod = 13 * 60, wakeTod = 14 * 60, zone = zone, isNap = true, id = 2)
        assertEquals(60, s.durationMinutes)
    }

    @Test fun buildSession_anchorsToMostRecentWake() {
        val morning = LocalDate.of(2026, 1, 10).atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        val evening = LocalDate.of(2026, 1, 10).atTime(22, 0).atZone(zone).toInstant().toEpochMilli()

        val a = buildSession(23 * 60, 7 * 60, morning, zone, isNap = false) // logged in the morning
        val b = buildSession(23 * 60, 7 * 60, evening, zone, isNap = false) // logged in the evening

        assertEquals(LocalDate.of(2026, 1, 10),
            Instant.ofEpochMilli(a.endMillis).atZone(zone).toLocalDate())
        assertEquals(LocalDate.of(2026, 1, 10),
            Instant.ofEpochMilli(b.endMillis).atZone(zone).toLocalDate())
    }
}
