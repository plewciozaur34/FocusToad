package com.plewciozaur34.focustoad.limit

import androidx.datastore.preferences.core.mutablePreferencesOf
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class LimitStoreTest {
    private val none: (DailyLimit) -> Boolean = { false }
    private val all: (DailyLimit) -> Boolean = { true }

    private val fun1 = DailyLimit(
        name = "Fun",
        days = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
        minutes = 45,
        apps = setOf("a", "b")
    )
    private val video = fun1.copy(name = "", minutes = 90, apps = setOf("c"))

    @Test
    fun savedLimitsComeBackOldestFirst() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        preferences.putLimit(video, none)

        assertEquals(listOf(fun1.copy(id = 1), video.copy(id = 2)), preferences.limits())
    }

    @Test
    fun savingAgainReplacesTheLimit() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        val changed = fun1.copy(id = 1, name = "  Games ", enabled = false, minutes = 120)
        preferences.putLimit(changed, none)

        assertEquals(listOf(changed.copy(name = "Games")), preferences.limits())
    }

    @Test
    fun removingLeavesTheOthers() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        preferences.putLimit(video, none)
        preferences.removeLimit(1, none)

        assertEquals(listOf(video.copy(id = 2)), preferences.limits())
    }

    @Test
    fun deletedLimitIsNotBroughtBackBySaving() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        preferences.removeLimit(1, none)
        preferences.putLimit(fun1.copy(id = 1), none)

        assertEquals(emptyList<DailyLimit>(), preferences.limits())
    }

    @Test
    fun aLockedLimitKeepsOnlyStricterChanges() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        preferences.putLimit(
            fun1.copy(id = 1, name = "x", minutes = 300, apps = setOf("c"), enabled = false),
            all
        )

        assertEquals(listOf(fun1.copy(id = 1, apps = setOf("a", "b", "c"))), preferences.limits())
    }

    @Test
    fun aLockedLimitCannotBeRemoved() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1, none)
        preferences.removeLimit(1, all)

        assertEquals(listOf(fun1.copy(id = 1)), preferences.limits())
    }

    @Test
    fun timeIsSavedOnAFiveMinuteStep() {
        val preferences = mutablePreferencesOf()
        preferences.putLimit(fun1.copy(minutes = 2000), none)

        assertEquals(LIMIT_MAX_MINUTES, preferences.limits().single().minutes)
    }
}
