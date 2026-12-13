package com.plewciozaur34.focustoad.schedule

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.plewciozaur34.focustoad.blocking.isPeriodActive
import com.plewciozaur34.focustoad.blocking.onlyStricter
import java.time.DayOfWeek
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val KEY_IDS = stringSetPreferencesKey("period_ids")

/** The names under which one period is saved. */
private class PeriodKeys(id: Int) {
    val name = stringPreferencesKey("period_${id}_name")
    val days = stringSetPreferencesKey("period_${id}_days")
    val start = intPreferencesKey("period_${id}_start")
    val end = intPreferencesKey("period_${id}_end")
    val apps = stringSetPreferencesKey("period_${id}_apps")
    val enabled = booleanPreferencesKey("period_${id}_enabled")
}

private val Context.scheduleDataStore by preferencesDataStore(
    name = "schedules",
    // A damaged file starts over with no periods, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

private fun Preferences.periodIds(): List<Int> =
    this[KEY_IDS].orEmpty().mapNotNull { it.toIntOrNull() }.sorted()

/** Every saved period, oldest first. */
fun Preferences.periods(): List<SchedulePeriod> = periodIds().map { id ->
    val keys = PeriodKeys(id)
    val defaults = SchedulePeriod()
    SchedulePeriod(
        id = id,
        name = this[keys.name].orEmpty(),
        days = this[keys.days].orEmpty()
            .mapNotNull { saved -> DayOfWeek.entries.find { it.name == saved } }
            .toSet(),
        startMinutes = this[keys.start] ?: defaults.startMinutes,
        endMinutes = this[keys.end] ?: defaults.endMinutes,
        apps = this[keys.apps].orEmpty(),
        enabled = this[keys.enabled] ?: true
    )
}

/**
 * Saves [draft], replacing the period with the same id. A new period gets the next free id. A period
 * that has been deleted in the meantime stays deleted. While the saved one is blocking at [now],
 * only the apps the draft adds are kept.
 */
fun MutablePreferences.putPeriod(draft: SchedulePeriod, now: LocalDateTime) {
    val ids = periodIds()
    if (draft.id != NEW_PERIOD_ID && draft.id !in ids) return
    val saved = periods().find { it.id == draft.id }
    val period =
        if (saved != null && isPeriodActive(saved, now)) onlyStricter(saved, draft) else draft
    val id = if (period.id == NEW_PERIOD_ID) (ids.maxOrNull() ?: NEW_PERIOD_ID) + 1 else period.id
    val keys = PeriodKeys(id)
    this[KEY_IDS] = this[KEY_IDS].orEmpty() + id.toString()
    this[keys.name] = period.name.trim()
    this[keys.days] = period.days.map { it.name }.toSet()
    this[keys.start] = period.startMinutes
    this[keys.end] = period.endMinutes
    this[keys.apps] = period.apps
    this[keys.enabled] = period.enabled
}

/** Removes a period, unless it is blocking at [now]. */
fun MutablePreferences.removePeriod(id: Int, now: LocalDateTime) {
    if (periods().any { it.id == id && isPeriodActive(it, now) }) return
    val keys = PeriodKeys(id)
    this[KEY_IDS] = this[KEY_IDS].orEmpty() - id.toString()
    remove(keys.name)
    remove(keys.days)
    remove(keys.start)
    remove(keys.end)
    remove(keys.apps)
    remove(keys.enabled)
}

/** Saves the schedule periods. */
class ScheduleStore(private val context: Context) {
    /** Sends the new list every time it changes. */
    val periods: Flow<List<SchedulePeriod>> = context.scheduleDataStore.data.map { it.periods() }

    suspend fun save(period: SchedulePeriod) {
        context.scheduleDataStore.edit { it.putPeriod(period, LocalDateTime.now()) }
    }

    suspend fun delete(id: Int) {
        context.scheduleDataStore.edit { it.removePeriod(id, LocalDateTime.now()) }
    }

    suspend fun setEnabled(id: Int, enabled: Boolean) {
        context.scheduleDataStore.edit { preferences ->
            val period = preferences.periods().find { it.id == id } ?: return@edit
            preferences.putPeriod(period.copy(enabled = enabled), LocalDateTime.now())
        }
    }
}
