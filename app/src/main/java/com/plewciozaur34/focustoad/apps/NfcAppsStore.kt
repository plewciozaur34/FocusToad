package com.plewciozaur34.focustoad.apps

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val FILE_NAME = "nfc"
private val KEY_APPS = stringSetPreferencesKey("blocked_apps")
private val KEY_ON = booleanPreferencesKey("nfc_on")

private val Context.nfcDataStore by preferencesDataStore(
    name = FILE_NAME,
    // A damaged file starts over with no apps chosen, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    // Moves the choice saved by earlier versions, which used SharedPreferences.
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, FILE_NAME)) }
)

/** Saves which apps the NFC tag blocks, as a set of package names, and whether blocking is on. */
class NfcAppsStore(private val context: Context) {
    /** Whether NFC blocking is on. Off until it is first switched on. */
    val isOn: Flow<Boolean> =
        context.nfcDataStore.data.map { preferences -> preferences[KEY_ON] ?: false }

    suspend fun setOn(on: Boolean) {
        context.nfcDataStore.edit { preferences -> preferences[KEY_ON] = on }
    }

    /** The saved choice. Sends the new set every time it changes. */
    val apps: Flow<Set<String>> =
        context.nfcDataStore.data.map { preferences -> preferences[KEY_APPS].orEmpty() }

    /** Adds or removes one app, starting from what is saved, so quick taps don't undo each other. */
    suspend fun setBlocked(packageName: String, blocked: Boolean) {
        context.nfcDataStore.edit { preferences ->
            val saved = preferences[KEY_APPS].orEmpty()
            preferences[KEY_APPS] = if (blocked) saved + packageName else saved - packageName
        }
    }
}
