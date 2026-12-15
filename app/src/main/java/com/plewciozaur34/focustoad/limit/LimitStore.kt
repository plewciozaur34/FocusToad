package com.plewciozaur34.focustoad.limit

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
import com.plewciozaur34.focustoad.blocking.isLimitReached
import com.plewciozaur34.focustoad.blocking.onlyStricter
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val KEY_IDS = stringSetPreferencesKey("limit_ids")

/** The names under which one limit is saved. */
private class LimitKeys(id: Int) {
    val name = stringPreferencesKey("limit_${id}_name")
    val days = stringSetPreferencesKey("limit_${id}_days")
    val minutes = intPreferencesKey("limit_${id}_minutes")
    val apps = stringSetPreferencesKey("limit_${id}_apps")
    val enabled = booleanPreferencesKey("limit_${id}_enabled")
}

private val Context.limitDataStore by preferencesDataStore(
    name = "limits",
    // A damaged file starts over with no limits, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

private fun Preferences.limitIds(): List<Int> =
    this[KEY_IDS].orEmpty().mapNotNull { it.toIntOrNull() }.sorted()

/** Every saved limit, oldest first. */
fun Preferences.limits(): List<DailyLimit> = limitIds().map { id ->
    val keys = LimitKeys(id)
    DailyLimit(
        id = id,
        name = this[keys.name].orEmpty(),
        days = this[keys.days].orEmpty()
            .mapNotNull { saved -> DayOfWeek.entries.find { it.name == saved } }
            .toSet(),
        minutes = this[keys.minutes] ?: DailyLimit().minutes,
        apps = this[keys.apps].orEmpty(),
        enabled = this[keys.enabled] ?: true
    )
}

/**
 * Saves [draft], replacing the limit with the same id. A new limit gets the next free id. A limit
 * that has been deleted in the meantime stays deleted. While the saved one is [locked], because
 * its time has run out today, it can only be made stricter.
 */
fun MutablePreferences.putLimit(draft: DailyLimit, locked: (DailyLimit) -> Boolean) {
    val ids = limitIds()
    if (draft.id != NEW_LIMIT_ID && draft.id !in ids) return
    val saved = limits().find { it.id == draft.id }
    val limit = if (saved != null && locked(saved)) onlyStricter(saved, draft) else draft
    val id = if (limit.id == NEW_LIMIT_ID) (ids.maxOrNull() ?: NEW_LIMIT_ID) + 1 else limit.id
    val keys = LimitKeys(id)
    this[KEY_IDS] = this[KEY_IDS].orEmpty() + id.toString()
    this[keys.name] = limit.name.trim()
    this[keys.days] = limit.days.map { it.name }.toSet()
    this[keys.minutes] = stepLimitMinutes(limit.minutes, 0)
    this[keys.apps] = limit.apps
    this[keys.enabled] = limit.enabled
}

/** Removes a limit, unless it is [locked]. */
fun MutablePreferences.removeLimit(id: Int, locked: (DailyLimit) -> Boolean) {
    if (limits().any { it.id == id && locked(it) }) return
    val keys = LimitKeys(id)
    this[KEY_IDS] = this[KEY_IDS].orEmpty() - id.toString()
    remove(keys.name)
    remove(keys.days)
    remove(keys.minutes)
    remove(keys.apps)
    remove(keys.enabled)
}

/**
 * Saves the daily limits. A limit whose time has run out today can only be made stricter. How long
 * each app was used today is read with [usedToday] just before each change.
 */
class LimitStore(
    private val context: Context,
    private val usedToday: suspend () -> Map<String, Long> = { readUsedToday(context) }
) {
    /** Sends the new list every time it changes. */
    val limits: Flow<List<DailyLimit>> = context.limitDataStore.data.map { it.limits() }

    suspend fun save(limit: DailyLimit) {
        val locked = lockedNow()
        context.limitDataStore.edit { it.putLimit(limit, locked) }
    }

    suspend fun delete(id: Int) {
        val locked = lockedNow()
        context.limitDataStore.edit { it.removeLimit(id, locked) }
    }

    suspend fun setEnabled(id: Int, enabled: Boolean) {
        val locked = lockedNow()
        context.limitDataStore.edit { preferences ->
            val limit = preferences.limits().find { it.id == id } ?: return@edit
            // Switching off is not stricter, so a locked limit stays on.
            if (!enabled && locked(limit)) return@edit
            preferences.putLimit(limit.copy(enabled = enabled), locked)
        }
    }

    /** Which limits have run out, judged by the time used so far today. */
    private suspend fun lockedNow(): (DailyLimit) -> Boolean {
        val used = usedToday()
        val today = LocalDate.now().dayOfWeek
        return { isLimitReached(it, used, today) }
    }
}
