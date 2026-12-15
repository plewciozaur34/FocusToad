package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleRulesTest {
    // 14 December 2026 is a Monday.
    private fun monday(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, 14, hour, minute)

    private val work = SchedulePeriod(
        days = setOf(DayOfWeek.MONDAY),
        startMinutes = 9 * 60,
        endMinutes = 17 * 60,
        apps = setOf("a")
    )
    private val night = work.copy(startMinutes = 23 * 60, endMinutes = 7 * 60)

    @Test
    fun periodBlocksFromItsStartUntilItsEnd() {
        assertFalse(isPeriodActive(work, monday(8, 59)))
        assertTrue(isPeriodActive(work, monday(9)))
        assertTrue(isPeriodActive(work, monday(16, 59)))
        assertFalse(isPeriodActive(work, monday(17)))
    }

    @Test
    fun periodOnlyBlocksOnItsDays() {
        assertFalse(isPeriodActive(work, monday(10).plusDays(1)))
    }

    @Test
    fun switchedOffPeriodDoesNotBlock() {
        assertFalse(isPeriodActive(work.copy(enabled = false), monday(10)))
    }

    @Test
    fun overnightPeriodRunsIntoTheNextDay() {
        assertTrue(isPeriodActive(night, monday(23)))
        assertTrue(isPeriodActive(night, monday(6, 59).plusDays(1)))
        assertFalse(isPeriodActive(night, monday(7).plusDays(1)))
        // Monday is the day it starts on, so Monday morning belongs to Sunday.
        assertFalse(isPeriodActive(night, monday(6)))
    }

    @Test
    fun overnightPeriodRunsFromSundayIntoMonday() {
        val sunday = night.copy(days = setOf(DayOfWeek.SUNDAY))
        assertTrue(isPeriodActive(sunday, monday(6)))
    }

    @Test
    fun openAppIsCoveredOnlyWhenItsBlockStarts() {
        assertTrue(hasJustBeenBlocked("a", before = emptySet(), current = setOf("a")))
        assertFalse(hasJustBeenBlocked("a", before = setOf("a"), current = setOf("a")))
        assertFalse(hasJustBeenBlocked("a", before = setOf("a"), current = emptySet()))
        assertFalse(hasJustBeenBlocked("b", before = emptySet(), current = setOf("a")))
    }

    private val nfc = BlockReason.NFC
    private val schedule = BlockReason.SCHEDULE
    private val limit = BlockReason.LIMIT

    @Test
    fun blockedScreenKeepsItsReasonUntilThePeriodEnds() {
        assertEquals(setOf(schedule), reasonsAt(setOf(schedule), monday(17), null, monday(16, 59)))
        assertEquals(emptySet<BlockReason>(), reasonsAt(setOf(schedule), monday(17), null, monday(17)))
        assertEquals(setOf(nfc), reasonsAt(setOf(nfc, schedule), monday(17), null, monday(17)))
        assertEquals(setOf(nfc), reasonsAt(setOf(nfc), null, null, monday(17)))
        assertEquals(setOf(schedule), reasonsAt(setOf(schedule), null, null, monday(17)))
    }

    @Test
    fun limitReasonLastsUntilMidnight() {
        val midnight = monday(0).plusDays(1)
        assertEquals(setOf(limit), reasonsAt(setOf(limit), null, midnight, monday(23, 59)))
        assertEquals(emptySet<BlockReason>(), reasonsAt(setOf(limit), null, midnight, midnight))
        assertEquals(setOf(limit), reasonsAt(setOf(schedule, limit), monday(17), midnight, monday(17)))
    }

    @Test
    fun blockIsActiveWithNfcOnOrAPeriodRunningOrALimitRunOut() {
        assertTrue(isBlockActive(nfcOn = true, emptyList(), monday(10), limitReached = false))
        assertTrue(isBlockActive(nfcOn = false, listOf(work), monday(10), limitReached = false))
        assertTrue(isBlockActive(nfcOn = false, emptyList(), monday(10), limitReached = true))
        assertFalse(isBlockActive(nfcOn = false, listOf(work), monday(18), limitReached = false))
    }

    @Test
    fun limitBlockEndsAtMidnight() {
        val midnight = monday(0).plusDays(1)
        assertEquals(midnight, blockEnd("a", emptyList(), midnight, monday(10)))
    }

    @Test
    fun limitAndPeriodThatFollowOnCountAsOne() {
        val midnight = monday(0).plusDays(1)
        // The schedule ends at 17:00, but the limit lasts until midnight.
        assertEquals(midnight, blockEnd("a", listOf(work), midnight, monday(10)))
        // A night period that starts before midnight carries on after it.
        assertEquals(monday(7).plusDays(1), blockEnd("a", listOf(night), midnight, monday(10)))
    }

    @Test
    fun nothingBlockingEndsNow() {
        assertEquals(monday(18), blockEnd("a", listOf(work), null, monday(18)))
    }

    @Test
    fun endOfOnePeriod() {
        assertEquals(monday(17), scheduleEnd("a", listOf(work), monday(10)))
        assertEquals(monday(7).plusDays(1), scheduleEnd("a", listOf(night), monday(23, 30)))
    }

    @Test
    fun periodsThatFollowOnCountAsOne() {
        val evening = work.copy(startMinutes = 17 * 60, endMinutes = 19 * 60)
        assertEquals(monday(19), scheduleEnd("a", listOf(work, evening), monday(10)))
    }

    @Test
    fun periodsForOtherAppsDoNotCount() {
        val later = work.copy(startMinutes = 16 * 60, endMinutes = 20 * 60, apps = setOf("b"))
        assertEquals(monday(17), scheduleEnd("a", listOf(work, later), monday(10)))
    }

    @Test
    fun noEndWhenPeriodsLeaveNoGap() {
        val always = work.copy(days = DayOfWeek.entries.toSet(), startMinutes = 0, endMinutes = 720)
        val rest = always.copy(startMinutes = 720, endMinutes = 0)
        assertNull(scheduleEnd("a", listOf(always, rest), monday(10)))
    }

    @Test
    fun onlyAddedAppsAreKeptFromAnEditOfARunningPeriod() {
        val draft = work.copy(
            name = "Later",
            days = emptySet(),
            startMinutes = 0,
            apps = setOf("b"),
            enabled = false
        )
        assertEquals(work.copy(apps = setOf("a", "b")), onlyStricter(work, draft))
    }
}
