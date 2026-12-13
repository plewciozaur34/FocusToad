package com.plewciozaur34.focustoad.blocking

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val KEY_STARTED_AT = longPreferencesKey("started_at")
private val KEY_STARTED_ELAPSED = longPreferencesKey("started_elapsed")
private val KEY_BOOT_COUNT = intPreferencesKey("boot_count")
private val KEY_DURATION = longPreferencesKey("duration")

private const val MS_PER_MINUTE = 60_000L

private val Context.breakDataStore by preferencesDataStore(
    name = "emergency_break",
    // A damaged file starts over with no break taken, instead of crashing on every launch.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Whether the phone sets its date and time itself, instead of them being set by hand. */
fun isClockAutomatic(context: Context): Boolean =
    Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1

/** Right now, as the emergency break and the lost-tag reset count it. */
fun currentMoment(context: Context): Moment = Moment(
    wallMs = System.currentTimeMillis(),
    elapsedMs = SystemClock.elapsedRealtime(),
    bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)
)

/** Saves the last emergency break, so it survives closing the app and restarting the phone. */
class BreakStore(private val context: Context) {
    /** The last break taken, or null if there has never been one. */
    val lastBreak: Flow<EmergencyBreak?> = context.breakDataStore.data.map { it.lastBreak() }

    /**
     * Starts a break of [minutes]. Does nothing if today's break has been used, or nothing is
     * blocked. [blockActive] is read at the moment of saving.
     */
    suspend fun start(minutes: Int, blockActive: Flow<Boolean>) {
        context.breakDataStore.edit { preferences ->
            val now = currentMoment(context)
            // Checked here, together with the write, so two quick taps give only one break.
            val status = breakStatus(preferences.lastBreak(), now, ZoneId.systemDefault())
            if (!canStartBreak(status, blockActive.first())) return@edit
            preferences[KEY_STARTED_AT] = now.wallMs
            preferences[KEY_STARTED_ELAPSED] = now.elapsedMs
            preferences[KEY_BOOT_COUNT] = now.bootCount
            preferences[KEY_DURATION] = minutes * MS_PER_MINUTE
        }
    }

    /** Ends a running break now. It still counts as today's break. */
    suspend fun end() {
        context.breakDataStore.edit { preferences ->
            val now = currentMoment(context)
            val running = preferences.lastBreak()
            if (running != null && isOnBreak(running, now)) {
                preferences[KEY_DURATION] = now.elapsedMs - running.start.elapsedMs
            }
        }
    }

    private fun Preferences.lastBreak(): EmergencyBreak? {
        val startedAt = this[KEY_STARTED_AT] ?: return null
        val startedElapsed = this[KEY_STARTED_ELAPSED] ?: return null
        val bootCount = this[KEY_BOOT_COUNT] ?: return null
        val duration = this[KEY_DURATION] ?: return null
        return EmergencyBreak(Moment(startedAt, startedElapsed, bootCount), duration)
    }
}
