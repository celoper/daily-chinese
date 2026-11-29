package com.dailychineseword.work

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordScheduleTest {

    private val zone = ZoneId.systemDefault()

    private fun at(text: String): Long =
        java.time.LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `interval delays land on the next multiple of the interval`() {
        val now = at("2026-03-04T10:07:00")
        val intervalMs = 180 * 60_000L

        assertEquals(intervalMs - (now % intervalMs), WordSchedule.nextDelayMillis(180, now))
    }

    @Test
    fun `a delay is never zero`() {
        val boundary = at("2026-03-04T09:00:00")
        assertTrue(WordSchedule.nextDelayMillis(180, boundary) >= 1_000L)
    }

    @Test
    fun `the daily option waits for local midnight`() {
        val now = at("2026-03-04T23:15:00")
        val delay = WordSchedule.nextDelayMillis(1440, now)

        val expected = at("2026-03-05T00:00:00") - now
        assertEquals(expected, delay)
    }

    @Test
    fun `every offered interval produces a usable delay`() {
        val now = at("2026-03-04T18:41:00")
        listOf(30, 60, 180, 360, 720, 1440).forEach { minutes ->
            val delay = WordSchedule.nextDelayMillis(minutes, now)
            assertTrue("interval $minutes", delay in 1_000..(minutes * 60_000L))
        }
    }

    @Test
    fun `an interval boundary moves the slot forward`() {
        val intervalMs = 180 * 60_000L
        val now = at("2026-03-04T10:07:00")
        val next = now + WordSchedule.nextDelayMillis(180, now)
        assertEquals(now / intervalMs + 1, next / intervalMs)
        assertEquals(0L, next % intervalMs)
    }
}