package com.plewciozaur34.focustoad.apps

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.plewciozaur34.focustoad.blocking.canChangeNfcApp
import com.plewciozaur34.focustoad.nfc.RegisteredTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val FILE_NAME = "nfc"
private val KEY_APPS = stringSetPreferencesKey("blocked_apps")
private val KEY_ON = booleanPreferencesKey("nfc_on")
private val KEY_TAG_SECRET = stringPreferencesKey("tag_secret")
private val KEY_TAG_UID = stringPreferencesKey("tag_uid")

private val Context.nfcDataStore by preferencesDataStore(
    name = FILE_NAME,
    // A damaged file starts over with no apps chosen, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    // Moves the choice saved by earlier versions, which used SharedPreferences.
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, FILE_NAME)) }
)

/** Saves which apps the NFC tag blocks, as a set of package names, whether blocking is on, and the registered tag. */
class NfcAppsStore(private val context: Context) {
    /** Whether NFC blocking is on. Off until it is first switched on. */
    val isOn: Flow<Boolean> =
        context.nfcDataStore.data.map { preferences -> preferences[KEY_ON] ?: false }

    suspend fun setOn(on: Boolean) {
        context.nfcDataStore.edit { preferences -> preferences[KEY_ON] = on }
    }

    /** The registered NFC tag, or null if none has been registered. */
    val tag: Flow<RegisteredTag?> = context.nfcDataStore.data.map { preferences ->
        val secret = preferences[KEY_TAG_SECRET]
        val uid = preferences[KEY_TAG_UID]
        if (secret != null && uid != null) RegisteredTag(secret, uid) else null
    }

    suspend fun setTag(tag: RegisteredTag) {
        context.nfcDataStore.edit { preferences ->
            preferences[KEY_TAG_SECRET] = tag.secret
            preferences[KEY_TAG_UID] = tag.uid
        }
    }

    /** The saved choice. Sends the new set every time it changes. */
    val apps: Flow<Set<String>> =
        context.nfcDataStore.data.map { preferences -> preferences[KEY_APPS].orEmpty() }

    /**
     * Adds or removes one app, starting from what is saved, so quick taps don't undo each other.
     * Removing does nothing while blocking is on.
     */
    suspend fun setBlocked(packageName: String, blocked: Boolean) {
        context.nfcDataStore.edit { preferences ->
            // Checked here, together with the write, so a tag tapped a moment ago counts too.
            if (!canChangeNfcApp(blocked, nfcOn = preferences[KEY_ON] ?: false)) return@edit
            val saved = preferences[KEY_APPS].orEmpty()
            preferences[KEY_APPS] = if (blocked) saved + packageName else saved - packageName
        }
    }
}
