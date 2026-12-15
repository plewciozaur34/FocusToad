package com.plewciozaur34.focustoad.limit

import com.plewciozaur34.focustoad.blocking.onlyStricter
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyLimitTest {
    private val limit = DailyLimit(
        id = 1,
        name = "Fun",
        days = setOf(DayOfWeek.MONDAY),
        minutes = 30,
        apps = setOf("a")
    )

    @Test
    fun aNewLimitIsEveryDayAndNeedsApps() {
        assertEquals(listOf(LimitProblem.NoApps), limitProblems(DailyLimit()))
    }

    @Test
    fun noDaysCannotBeSaved() {
        assertEquals(listOf(LimitProblem.NoDays), limitProblems(limit.copy(days = emptySet())))
    }

    @Test
    fun uninstalledAppsDontCount() {
        assertEquals(listOf(LimitProblem.NoApps), limitProblems(limit, installed = setOf("b")))
        assertEquals(emptyList<LimitProblem>(), limitProblems(limit, installed = setOf("a")))
    }

    @Test
    fun stepsStayBetweenFiveMinutesAndTwelveHours() {
        assertEquals(35, stepLimitMinutes(30, 5))
        assertEquals(90, stepLimitMinutes(30, 60))
        assertEquals(5, stepLimitMinutes(30, -60))
        assertEquals(5, stepLimitMinutes(5, -5))
        assertEquals(LIMIT_MAX_MINUTES, stepLimitMinutes(LIMIT_MAX_MINUTES - 5, 60))
    }

    @Test
    fun stepsStayBelowTheGivenMax() {
        assertEquals(30, stepLimitMinutes(30, 5, max = 30))
        assertEquals(25, stepLimitMinutes(30, -5, max = 30))
    }

    @Test
    fun stepsLandOnFiveMinutes() {
        assertEquals(10, stepLimitMinutes(7, 5))
        assertEquals(5, stepLimitMinutes(7, 0))
    }

    @Test
    fun aRunOutLimitCanOnlyBeMadeStricter() {
        val draft = limit.copy(
            name = "Other",
            days = setOf(DayOfWeek.TUESDAY),
            minutes = 60,
            apps = setOf("b"),
            enabled = false
        )
        assertEquals(
            limit.copy(days = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY), apps = setOf("a", "b")),
            onlyStricter(limit, draft)
        )
    }

    @Test
    fun aRunOutLimitCanBeLowered() {
        assertEquals(limit.copy(minutes = 10), onlyStricter(limit, limit.copy(minutes = 10)))
    }
}
