package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.limit.DailyLimit
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class LimitWarningsTest {
    private val minute = 60_000L

    private val social = DailyLimit(
        id = 1,
        days = setOf(DayOfWeek.MONDAY),
        minutes = 30,
        apps = setOf("a", "b")
    )
    private val games = DailyLimit(id = 2, minutes = 60, apps = setOf("c"))

    private fun warn(
        open: String?,
        used: Map<String, Long>,
        limits: List<DailyLimit> = listOf(social, games),
        day: DayOfWeek = DayOfWeek.MONDAY
    ) = limitsToWarn(open, limits, used, day)

    @Test
    fun warnsFromFiveMinutesLeftUntilItRunsOut() {
        assertEquals(emptyList<DailyLimit>(), warn("a", mapOf("a" to 24 * minute)))
        assertEquals(listOf(social), warn("a", mapOf("a" to 25 * minute)))
        assertEquals(listOf(social), warn("a", mapOf("a" to 30 * minute - 1)))
        assertEquals(emptyList<DailyLimit>(), warn("a", mapOf("a" to 30 * minute)))
    }

    @Test
    fun appsOfAGroupAddUp() {
        val used = mapOf("a" to 20 * minute, "b" to 6 * minute)
        assertEquals(listOf(social), warn("b", used))
    }

    @Test
    fun onlyWhileOneOfItsAppsIsOpen() {
        val used = mapOf("a" to 26 * minute)
        assertEquals(emptyList<DailyLimit>(), warn("c", used))
        assertEquals(emptyList<DailyLimit>(), warn(null, used))
        // Still warnable, so a warning already shown stays after leaving the app.
        assertEquals(listOf(social), warnableLimits(listOf(social, games), used, DayOfWeek.MONDAY))
    }

    @Test
    fun noWarningOnOtherDaysOrWhenSwitchedOff() {
        val used = mapOf("a" to 26 * minute)
        assertEquals(emptyList<DailyLimit>(), warn("a", used, day = DayOfWeek.TUESDAY))
        assertEquals(
            emptyList<DailyLimit>(),
            warn("a", used, limits = listOf(social.copy(enabled = false)))
        )
    }

    @Test
    fun aShortLimitWarnsAsSoonAsItsAppOpens() {
        val short = social.copy(minutes = 5)
        assertEquals(listOf(short), warn("a", emptyMap(), limits = listOf(short)))
    }

    @Test
    fun raisingTheTimeTakesTheWarningAway() {
        val used = mapOf("a" to 26 * minute)
        val raised = social.copy(minutes = 60)
        assertEquals(emptyList<DailyLimit>(), warnableLimits(listOf(raised), used, DayOfWeek.MONDAY))
    }

    @Test
    fun waitsUntilTheWarningOrTheEnd() {
        assertEquals(60_000L, nextLimitCheckMs(30 * minute, 60_000L))
        assertEquals(30_000L, nextLimitCheckMs(5 * minute + 30_000L, 60_000L))
        assertEquals(45_000L, nextLimitCheckMs(45_000L, 60_000L))
        assertEquals(60_000L, nextLimitCheckMs(4 * minute, 60_000L))
        assertEquals(60_000L, nextLimitCheckMs(0, 60_000L))
        // Never a busy loop just before the warning or the end.
        assertEquals(1000L, nextLimitCheckMs(5 * minute + 1, 60_000L))
        assertEquals(1000L, nextLimitCheckMs(1, 60_000L))
    }

    @Test
    fun minutesLeftAreRoundedUp() {
        assertEquals(5, warningMinutes(5 * minute))
        assertEquals(5, warningMinutes(4 * minute + 1))
        assertEquals(1, warningMinutes(1))
    }
}
