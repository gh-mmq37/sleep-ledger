package com.sleepledger.app.domain

import com.sleepledger.app.data.SleepSession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Parse "HH:MM" (24-hour) into minutes since midnight, or null if invalid. */
fun parseHHMM(s: String): Int? {
    val parts = s.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

/** The local calendar date on which a session ENDED (its "wake date"). */
fun wakeDateOf(startMillis: Long, endMillis: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(endMillis).atZone(zone).toLocalDate()

/**
 * Build a session from two times-of-day, anchored to the most recent occurrence of
 * the wake time at/before "now", so logging in the morning or evening both work.
 */
fun buildSession(bedTod: Int, wakeTod: Int, nowMillis: Long, zone: ZoneId, isNap: Boolean): SleepSession {
    val zdt = Instant.ofEpochMilli(nowMillis).atZone(zone)
    val nowTod = zdt.hour * 60 + zdt.minute
    val daysBack = if (wakeTod <= nowTod) 0L else 1L
    val wakeDate = zdt.toLocalDate().minusDays(daysBack)
    return buildSessionOnDate(wakeDate, bedTod, wakeTod, zone, isNap, id = nowMillis)
}

/**
 * Build a session for an explicit wake date and pair of times-of-day. If the bed
 * time is later in the clock than the wake time, the sleep is assumed to have
 * started the previous evening (the normal overnight case).
 */
fun buildSessionOnDate(
    wakeDate: LocalDate,
    bedTod: Int,
    wakeTod: Int,
    zone: ZoneId,
    isNap: Boolean,
    id: Long,
): SleepSession {
    val wakeInstant = wakeDate.atTime(wakeTod / 60, wakeTod % 60).atZone(zone).toInstant().toEpochMilli()
    val durationMin = ((wakeTod - bedTod) % 1440 + 1440) % 1440
    val bedInstant = wakeInstant - durationMin * 60_000L
    return SleepSession(id = id, startMillis = bedInstant, endMillis = wakeInstant, isNap = isNap)
}
