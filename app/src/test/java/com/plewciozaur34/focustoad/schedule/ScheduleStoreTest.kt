package com.plewciozaur34.focustoad.schedule

import androidx.datastore.preferences.core.mutablePreferencesOf
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleStoreTest {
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
        preferences.putPeriod(work)
        preferences.putPeriod(sleep)

        assertEquals(listOf(work.copy(id = 1), sleep.copy(id = 2)), preferences.periods())
    }

    @Test
    fun savingAgainReplacesThePeriod() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work)
        val changed = work.copy(id = 1, name = "  Study ", enabled = false, apps = setOf("c"))
        preferences.putPeriod(changed)

        assertEquals(listOf(changed.copy(name = "Study")), preferences.periods())
    }

    @Test
    fun removingLeavesTheOthers() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work)
        preferences.putPeriod(sleep)
        preferences.removePeriod(1)

        assertEquals(listOf(sleep.copy(id = 2)), preferences.periods())
    }

    @Test
    fun deletedPeriodIsNotBroughtBackBySaving() {
        val preferences = mutablePreferencesOf()
        preferences.putPeriod(work)
        preferences.removePeriod(1)
        preferences.putPeriod(work.copy(id = 1))

        assertEquals(emptyList<SchedulePeriod>(), preferences.periods())
    }
}
