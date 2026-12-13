package com.plewciozaur34.focustoad.blocking

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINUTE = 60_000L

class EmergencyBreakTest {
    private val zone = ZoneId.of("Europe/Warsaw")

    private fun clock(day: Int, hour: Int, minute: Int): Long =
        LocalDateTime.of(2026, 12, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    /** A moment with a clock that has not been changed: both ways of counting move together. */
    private fun at(day: Int, hour: Int, minute: Int, bootCount: Int = 1) = Moment(
        wallMs = clock(day, hour, minute),
        elapsedMs = clock(day, hour, minute) - clock(13, 0, 0),
        bootCount = bootCount
    )

    private val lunch = EmergencyBreak(at(13, 12, 0), durationMs = 10 * MINUTE)

    @Test
    fun availableIfNeverTaken() {
        assertEquals(BreakStatus.Available, breakStatus(null, at(13, 12, 0), zone))
        assertFalse(isOnBreak(null, at(13, 12, 0)))
    }

    @Test
    fun runsForItsLength() {
        assertTrue(isOnBreak(lunch, at(13, 12, 9)))
        assertEquals(BreakStatus.Running(MINUTE), breakStatus(lunch, at(13, 12, 9), zone))
        assertFalse(isOnBreak(lunch, at(13, 12, 10)))
    }

    @Test
    fun usedForTheRestOfTheDay() {
        assertEquals(BreakStatus.Used, breakStatus(lunch, at(13, 23, 59), zone))
    }

    @Test
    fun availableAgainFromMidnight() {
        assertEquals(BreakStatus.Available, breakStatus(lunch, at(14, 0, 0), zone))
    }

    @Test
    fun breakOverMidnightKeepsRunning() {
        val late = EmergencyBreak(at(13, 23, 55), durationMs = 10 * MINUTE)
        assertEquals(BreakStatus.Running(4 * MINUTE), breakStatus(late, at(14, 0, 1), zone))
        assertEquals(BreakStatus.Available, breakStatus(late, at(14, 0, 5), zone))
    }

    @Test
    fun endedEarlyStillCountsAsUsed() {
        val ended = EmergencyBreak(at(13, 12, 0), durationMs = 2 * MINUTE)
        assertEquals(BreakStatus.Used, breakStatus(ended, at(13, 12, 3), zone))
    }

    @Test
    fun turningTheClockBackDoesNotReplayTheBreak() {
        // An hour after the break, with the clock set back into it.
        val rewound = at(13, 13, 0).copy(wallMs = clock(13, 12, 1))
        assertFalse(isOnBreak(lunch, rewound))
        assertEquals(BreakStatus.Used, breakStatus(lunch, rewound, zone))
    }

    @Test
    fun changingTheClockDoesNotStretchOrCutARunningBreak() {
        val rewound = at(13, 12, 9).copy(wallMs = clock(13, 12, 0))
        assertEquals(BreakStatus.Running(MINUTE), breakStatus(lunch, rewound, zone))
    }

    @Test
    fun restartingThePhoneEndsTheBreak() {
        val restarted = at(13, 12, 2, bootCount = 2).copy(elapsedMs = lunch.start.elapsedMs + MINUTE)
        assertFalse(isOnBreak(lunch, restarted))
        assertEquals(BreakStatus.Used, breakStatus(lunch, restarted, zone))
    }

    @Test
    fun turningTheClockBackADayGivesNoNewBreak() {
        assertEquals(BreakStatus.Used, breakStatus(lunch, at(13, 13, 0).copy(wallMs = clock(12, 12, 0)), zone))
    }

    @Test
    fun breakIsOnlyStartedWhileSomethingIsBlocked() {
        assertTrue(canStartBreak(BreakStatus.Available, blockActive = true))
        assertFalse(canStartBreak(BreakStatus.Available, blockActive = false))
        assertFalse(canStartBreak(BreakStatus.Used, blockActive = true))
        assertFalse(canStartBreak(BreakStatus.Running(MINUTE), blockActive = true))
    }

    @Test
    fun runningBreakIsShownEvenWhenNothingIsBlocked() {
        assertTrue(showsBreak(BreakStatus.Running(MINUTE), blockActive = false))
        assertFalse(showsBreak(BreakStatus.Used, blockActive = false))
        assertTrue(showsBreak(BreakStatus.Used, blockActive = true))
    }
}
