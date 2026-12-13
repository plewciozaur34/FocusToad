package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleWarningsTest {
    // 14 December 2026 is a Monday.
    private fun monday(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, 14, hour, minute)

    private val work = SchedulePeriod(
        days = setOf(DayOfWeek.MONDAY),
        startMinutes = 9 * 60,
        endMinutes = 17 * 60,
        apps = setOf("a", "b")
    )

    private fun upcoming(
        now: LocalDateTime,
        periods: List<SchedulePeriod> = listOf(work),
        nfcOn: Boolean = false,
        nfcApps: Set<String> = emptySet(),
        breakLeftMs: Long = 0
    ) = upcomingBlocks(periods, now, nfcOn, nfcApps, breakLeftMs)

    private val atNine = listOf(UpcomingBlock(monday(9), setOf("a", "b")))

    @Test
    fun warnsInTheFiveMinutesBeforeAStart() {
        assertEquals(emptyList<UpcomingBlock>(), upcoming(monday(8, 54)))
        assertEquals(atNine, upcoming(monday(8, 55)))
        assertEquals(atNine, upcoming(monday(8, 59)))
        assertEquals(emptyList<UpcomingBlock>(), upcoming(monday(9)))
    }

    @Test
    fun noWarningOnOtherDaysOrWhenSwitchedOff() {
        assertEquals(emptyList<UpcomingBlock>(), upcoming(monday(8, 55).plusDays(1)))
        val off = listOf(work.copy(enabled = false))
        assertEquals(emptyList<UpcomingBlock>(), upcoming(monday(8, 55), off))
    }

    @Test
    fun warnsBeforeMidnightAboutAStartJustAfterIt() {
        val early = work.copy(days = setOf(DayOfWeek.TUESDAY), startMinutes = 2)
        assertEquals(
            listOf(UpcomingBlock(monday(0, 2).plusDays(1), setOf("a", "b"))),
            upcoming(monday(23, 58), listOf(early))
        )
    }

    @Test
    fun appsTheTagBlocksAreLeftOut() {
        assertEquals(
            listOf(UpcomingBlock(monday(9), setOf("b"))),
            upcoming(monday(8, 55), nfcOn = true, nfcApps = setOf("a"))
        )
        assertEquals(
            emptyList<UpcomingBlock>(),
            upcoming(monday(8, 55), nfcOn = true, nfcApps = setOf("a", "b"))
        )
        assertEquals(atNine, upcoming(monday(8, 55), nfcOn = false, nfcApps = setOf("a")))
    }

    @Test
    fun noWarningWhenAPeriodRunsStraightIntoTheNext() {
        val morning = work.copy(startMinutes = 7 * 60, endMinutes = 9 * 60)
        assertEquals(
            emptyList<UpcomingBlock>(),
            upcoming(monday(8, 55), listOf(morning, work))
        )
    }

    @Test
    fun warnsWhenThereIsAGapBetweenPeriods() {
        val morning = work.copy(startMinutes = 7 * 60, endMinutes = 8 * 60 + 58)
        assertEquals(atNine, upcoming(monday(8, 55), listOf(morning, work)))
    }

    @Test
    fun periodsStartingTogetherGiveOneWarning() {
        val other = work.copy(apps = setOf("c"))
        assertEquals(
            listOf(UpcomingBlock(monday(9), setOf("a", "b", "c"))),
            upcoming(monday(8, 55), listOf(work, other))
        )
    }

    @Test
    fun noWarningWhenAnEmergencyBreakCoversTheStart() {
        assertEquals(
            emptyList<UpcomingBlock>(),
            upcoming(monday(8, 55), breakLeftMs = 10 * 60_000L)
        )
        assertEquals(atNine, upcoming(monday(8, 55), breakLeftMs = 2 * 60_000L))
    }
}
