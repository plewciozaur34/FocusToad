package com.plewciozaur34.focustoad.schedule

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SchedulePeriodTest {
    private val ready = SchedulePeriod(days = setOf(DayOfWeek.MONDAY), apps = setOf("a"))

    @Test
    fun periodWithDaysAndAppsCanBeSaved() {
        assertEquals(emptyList<PeriodProblem>(), periodProblems(ready))
    }

    @Test
    fun emptyPeriodNeedsDaysAndApps() {
        assertEquals(
            listOf(PeriodProblem.NoDays, PeriodProblem.NoApps),
            periodProblems(SchedulePeriod())
        )
    }

    @Test
    fun uninstalledAppsDoNotCount() {
        assertEquals(listOf(PeriodProblem.NoApps), periodProblems(ready, installed = setOf("b")))
        assertEquals(emptyList<PeriodProblem>(), periodProblems(ready, installed = setOf("a")))
    }

    @Test
    fun startAndEndCannotBeTheSame() {
        val period = ready.copy(startMinutes = 540, endMinutes = 540)
        assertEquals(listOf(PeriodProblem.SameTimes), periodProblems(period))
    }

    @Test
    fun endBeforeStartIsOvernight() {
        assertTrue(ready.copy(startMinutes = 23 * 60, endMinutes = 7 * 60).isOvernight)
        assertFalse(ready.isOvernight)
    }
}
