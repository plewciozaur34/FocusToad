package com.plewciozaur34.focustoad.apps

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.plewciozaur34.focustoad.blocking.Moment
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.blocking.canChangeNfcApp
import com.plewciozaur34.focustoad.blocking.canRequestReset
import com.plewciozaur34.focustoad.blocking.currentMoment
import com.plewciozaur34.focustoad.blocking.isClockAutomatic
import com.plewciozaur34.focustoad.blocking.isResetDue
import com.plewciozaur34.focustoad.nfc.RegisteredTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val FILE_NAME = "nfc"
private val KEY_APPS = stringSetPreferencesKey("blocked_apps")
private val KEY_ON = booleanPreferencesKey("nfc_on")
private val KEY_TAG_SECRET = stringPreferencesKey("tag_secret")
private val KEY_TAG_UID = stringPreferencesKey("tag_uid")
private val KEY_RESET_AT = longPreferencesKey("reset_at")
private val KEY_RESET_ELAPSED = longPreferencesKey("reset_elapsed")
private val KEY_RESET_BOOT_COUNT = intPreferencesKey("reset_boot_count")
private val KEY_RESET_CLOCK_AUTOMATIC = booleanPreferencesKey("reset_clock_automatic")

private val Context.nfcDataStore by preferencesDataStore(
    name = FILE_NAME,
    // A damaged file starts over with no apps chosen, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    // Moves the choice saved by earlier versions, which used SharedPreferences.
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, FILE_NAME)) }
)

/**
 * Saves which apps the NFC tag blocks, as a set of package names, whether blocking is on, the
 * registered tag and a requested lost-tag reset.
 */
class NfcAppsStore(private val context: Context) {
    /** Whether NFC blocking is on. Off until it is first switched on. */
    val isOn: Flow<Boolean> =
        context.nfcDataStore.data.map { preferences -> preferences[KEY_ON] ?: false }

    /** Switching blocking, by tag or button, also cancels a requested lost-tag reset. */
    suspend fun setOn(on: Boolean) {
        context.nfcDataStore.edit { preferences ->
            preferences[KEY_ON] = on
            preferences.removeResetRequest()
        }
    }

    /** When the waiting lost-tag reset was asked for, or null if none is waiting. */
    val resetRequest: Flow<ResetRequest?> =
        context.nfcDataStore.data.map { preferences -> preferences.resetRequest() }

    /** Starts the wait for a lost-tag reset. Does nothing while blocking is off, or if one waits. */
    suspend fun requestReset() {
        context.nfcDataStore.edit { preferences ->
            val nfcOn = preferences[KEY_ON] ?: false
            if (!canRequestReset(nfcOn, preferences.resetRequest())) return@edit
            val now = currentMoment(context)
            preferences[KEY_RESET_AT] = now.wallMs
            preferences[KEY_RESET_ELAPSED] = now.elapsedMs
            preferences[KEY_RESET_BOOT_COUNT] = now.bootCount
            preferences[KEY_RESET_CLOCK_AUTOMATIC] = isClockAutomatic(context)
        }
    }

    suspend fun cancelReset() {
        context.nfcDataStore.edit { preferences -> preferences.removeResetRequest() }
    }

    /** Turns blocking off if a requested reset has waited long enough. */
    suspend fun applyDueReset() {
        context.nfcDataStore.edit { preferences ->
            // Checked here, together with the write, so a reset cancelled a moment ago stays so.
            val due = isResetDue(
                preferences.resetRequest(), currentMoment(context), isClockAutomatic(context)
            )
            if (!due) return@edit
            preferences[KEY_ON] = false
            preferences.removeResetRequest()
        }
    }

    private fun Preferences.resetRequest(): ResetRequest? {
        val at = this[KEY_RESET_AT] ?: return null
        val elapsed = this[KEY_RESET_ELAPSED] ?: return null
        val bootCount = this[KEY_RESET_BOOT_COUNT] ?: return null
        val clockWasAutomatic = this[KEY_RESET_CLOCK_AUTOMATIC] ?: false
        return ResetRequest(Moment(at, elapsed, bootCount), clockWasAutomatic)
    }

    private fun MutablePreferences.removeResetRequest() {
        remove(KEY_RESET_AT)
        remove(KEY_RESET_ELAPSED)
        remove(KEY_RESET_BOOT_COUNT)
        remove(KEY_RESET_CLOCK_AUTOMATIC)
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
