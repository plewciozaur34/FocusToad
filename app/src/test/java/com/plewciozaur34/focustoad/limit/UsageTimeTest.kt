package com.plewciozaur34.focustoad.limit

import com.plewciozaur34.focustoad.blocking.isLimitReached
import com.plewciozaur34.focustoad.blocking.limitAppliesOn
import com.plewciozaur34.focustoad.blocking.limitTimeLeftMs
import com.plewciozaur34.focustoad.blocking.limitedApps
import com.plewciozaur34.focustoad.blocking.usedMinutes
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageTimeTest {
    private val minute = 60_000L

    // Times in minutes since the counting starts at 0.
    private fun resumed(at: Int, app: String = "a", screen: String = "main") =
        UsageEvent(at * minute, UsageEventKind.Resumed, app, screen)

    private fun paused(at: Int, app: String = "a", screen: String = "main") =
        UsageEvent(at * minute, UsageEventKind.Paused, app, screen)

    private fun count(vararg events: UsageEvent, to: Int = 100) =
        foregroundMillis(events.toList(), 0, to * minute).mapValues { it.value / minute }

    @Test
    fun countsFromResumeToPause() {
        assertEquals(mapOf("a" to 10L), count(resumed(5), paused(15)))
    }

    @Test
    fun addsUpSeveralVisits() {
        assertEquals(
            mapOf("a" to 15L),
            count(resumed(5), paused(15), resumed(20), paused(25))
        )
    }

    @Test
    fun anAppStillOpenCountsUntilNow() {
        assertEquals(mapOf("a" to 10L), count(resumed(90)))
    }

    @Test
    fun onlyTheTimeSinceTheStartCounts() {
        // Opened 10 minutes before midnight, closed 5 minutes after.
        assertEquals(mapOf("a" to 5L), count(resumed(-10), paused(5)))
    }

    @Test
    fun eventsAfterTheEndAreIgnored() {
        assertEquals(mapOf("a" to 10L), count(resumed(90), paused(120)))
    }

    @Test
    fun aPauseWithoutAResumeCountsNothing() {
        assertEquals(emptyMap<String, Long>(), count(paused(5)))
    }

    @Test
    fun switchingScreensInsideAnAppDoesNotStopIt() {
        // The second screen comes to the front just before the first one leaves.
        assertEquals(
            mapOf("a" to 20L),
            count(
                resumed(0, screen = "one"),
                resumed(10, screen = "two"),
                paused(10, screen = "one"),
                paused(20, screen = "two")
            )
        )
    }

    @Test
    fun screenOffStopsEveryApp() {
        assertEquals(
            mapOf("a" to 10L, "b" to 5L),
            count(
                resumed(0, "a"),
                resumed(5, "b"),
                UsageEvent(10 * minute, UsageEventKind.ScreenOff),
                // The pauses that follow screen-off don't count twice.
                paused(11, "a"),
                paused(11, "b")
            )
        )
    }

    @Test
    fun shutdownStopsEveryApp() {
        assertEquals(
            mapOf("a" to 10L),
            count(resumed(0), UsageEvent(10 * minute, UsageEventKind.Shutdown))
        )
    }

    @Test
    fun appsAreCountedSeparately() {
        assertEquals(
            mapOf("a" to 10L, "b" to 20L),
            count(resumed(0, "a"), paused(10, "a"), resumed(10, "b"), paused(30, "b"))
        )
    }

    @Test
    fun theOrderOfEventsDoesNotMatter() {
        assertEquals(mapOf("a" to 10L), count(paused(15), resumed(5)))
    }

    private val limit = DailyLimit(
        days = setOf(DayOfWeek.MONDAY),
        minutes = 30,
        apps = setOf("a", "b")
    )

    @Test
    fun aGroupSharesItsTimeInWholeMinutes() {
        val used = mapOf("a" to 10 * minute + 30_000, "b" to 5 * minute + 40_000, "c" to 60 * minute)
        assertEquals(16, usedMinutes(limit, used))
    }

    @Test
    fun anUnusedLimitHasUsedNothing() {
        assertEquals(0, usedMinutes(limit, emptyMap()))
    }

    @Test
    fun aLimitAppliesOnlyOnItsDaysWhileOn() {
        assertTrue(limitAppliesOn(limit, DayOfWeek.MONDAY))
        assertFalse(limitAppliesOn(limit, DayOfWeek.TUESDAY))
        assertFalse(limitAppliesOn(limit.copy(enabled = false), DayOfWeek.MONDAY))
    }

    @Test
    fun aLimitRunsOutWhenItsTimeIsUsedUp() {
        val justUnder = mapOf("a" to 20 * minute, "b" to 10 * minute - 1)
        val exactly = mapOf("a" to 20 * minute, "b" to 10 * minute)
        assertFalse(isLimitReached(limit, justUnder, DayOfWeek.MONDAY))
        assertTrue(isLimitReached(limit, exactly, DayOfWeek.MONDAY))
    }

    @Test
    fun aLimitDoesNotRunOutOnOtherDaysOrWhenOff() {
        val used = mapOf("a" to 60 * minute)
        assertFalse(isLimitReached(limit, used, DayOfWeek.TUESDAY))
        assertFalse(isLimitReached(limit.copy(enabled = false), used, DayOfWeek.MONDAY))
    }

    @Test
    fun allAppsOfARunOutGroupAreLimited() {
        val other = DailyLimit(minutes = 60, apps = setOf("c"))
        val used = mapOf("a" to 30 * minute, "c" to 30 * minute)
        assertEquals(setOf("a", "b"), limitedApps(listOf(limit, other), used, DayOfWeek.MONDAY))
    }

    @Test
    fun timeLeftIsTheLeastOfTheAppsLimits() {
        val single = DailyLimit(minutes = 15, apps = setOf("a"))
        val used = mapOf("a" to 10 * minute)
        assertEquals(5 * minute, limitTimeLeftMs("a", listOf(limit, single), used, DayOfWeek.MONDAY))
        assertEquals(20 * minute, limitTimeLeftMs("b", listOf(limit, single), used, DayOfWeek.MONDAY))
        assertEquals(null, limitTimeLeftMs("c", listOf(limit, single), used, DayOfWeek.MONDAY))
        // On Tuesday only the single-app limit counts.
        assertEquals(null, limitTimeLeftMs("b", listOf(limit, single), used, DayOfWeek.TUESDAY))
    }

    @Test
    fun timeLeftIsZeroOrLessOnceRunOut() {
        val used = mapOf("a" to 31 * minute)
        assertEquals(-minute, limitTimeLeftMs("a", listOf(limit), used, DayOfWeek.MONDAY))
    }
}
