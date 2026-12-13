package com.plewciozaur34.focustoad.settings

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.plewciozaur34.focustoad.blocking.canChangeBreakLength
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val KEY_NIGHT_START = intPreferencesKey("night_start")
private val KEY_NIGHT_END = intPreferencesKey("night_end")
private val KEY_BREAK_MINUTES = intPreferencesKey("break_minutes")

private val Context.settingsDataStore by preferencesDataStore(
    name = "settings",
    // A damaged file starts over with the defaults, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Saves what is set on the settings screen. */
class SettingsStore(private val context: Context) {
    val settings: Flow<Settings> = context.settingsDataStore.data.map { preferences ->
        settingsFrom(
            nightStart = preferences[KEY_NIGHT_START],
            nightEnd = preferences[KEY_NIGHT_END],
            breakMinutes = preferences[KEY_BREAK_MINUTES]
        )
    }

    suspend fun setNightStart(minutes: Int) {
        context.settingsDataStore.edit { preferences -> preferences[KEY_NIGHT_START] = minutes }
    }

    suspend fun setNightEnd(minutes: Int) {
        context.settingsDataStore.edit { preferences -> preferences[KEY_NIGHT_END] = minutes }
    }

    /** Does nothing while a block is active. [blockActive] is read at the moment of saving. */
    suspend fun setBreakMinutes(minutes: Int, blockActive: Flow<Boolean>) {
        context.settingsDataStore.edit { preferences ->
            if (!canChangeBreakLength(blockActive.first())) return@edit
            preferences[KEY_BREAK_MINUTES] = minutes
        }
    }
}
