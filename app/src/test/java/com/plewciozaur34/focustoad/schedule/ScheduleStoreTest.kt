package com.plewciozaur34.focustoad.schedule

import androidx.datastore.preferences.core.mutablePreferencesOf
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleStoreTest {
    // 14 December 2026 is a Monday. At 8:00 nothing below is blocking, at 10:00 "work" is.
    private val before = LocalDateTime.of(2026, 12, 14, 8, 0)
    private val during = LocalDateTime.of(2026, 12, 14, 10, 0)

    private val work = SchedulePeriod(
        name = "Work",
        days = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
        startMinutes = 540,
        endMinutes = 1020,
        apps = setOf("a", "b")
    )
    private val sleep = work.copy(name = "", startMinutes = 1380, endMinutes = 420)

    @Test
    fun savedPeriodsComeBackOldestFirst() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        preferences.putPeriod(sleep, before)

        assertEquals(listOf(work.copy(id = 1), sleep.copy(id = 2)), preferences.periods())
    }

    @Test
    fun savingAgainReplacesThePeriod() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        val changed = work.copy(id = 1, name = "  Study ", enabled = false, apps = setOf("c"))
        preferences.putPeriod(changed, before)

        assertEquals(listOf(changed.copy(name = "Study")), preferences.periods())
    }

    @Test
    fun removingLeavesTheOthers() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        preferences.putPeriod(sleep, before)
        preferences.removePeriod(1, before)

        assertEquals(listOf(sleep.copy(id = 2)), preferences.periods())
    }

    @Test
    fun deletedPeriodIsNotBroughtBackBySaving() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        preferences.removePeriod(1, before)
        preferences.putPeriod(work.copy(id = 1), before)

        assertEquals(emptyList<SchedulePeriod>(), preferences.periods())
    }

    @Test
    fun blockingPeriodCannotBeRemoved() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        preferences.removePeriod(1, during)

        assertEquals(listOf(work.copy(id = 1)), preferences.periods())
    }

    @Test
    fun onlyAppsCanBeAddedToABlockingPeriod() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work, before)
        preferences.putPeriod(work.copy(id = 1, enabled = false, apps = setOf("c")), during)

        assertEquals(listOf(work.copy(id = 1, apps = setOf("a", "b", "c"))), preferences.periods())
    }
}
