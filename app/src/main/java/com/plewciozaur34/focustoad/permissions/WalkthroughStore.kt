package com.plewciozaur34.focustoad.permissions

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val KEY_DONE = booleanPreferencesKey("walkthrough_done")

private val Context.walkthroughDataStore by preferencesDataStore(
    name = "walkthrough",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Remembers that the walkthrough has been gone through, so it only opens by itself once. */
class WalkthroughStore(private val context: Context) {
    val isDone: Flow<Boolean> =
        context.walkthroughDataStore.data.map { preferences -> preferences[KEY_DONE] ?: false }

    suspend fun setDone() {
        context.walkthroughDataStore.edit { preferences -> preferences[KEY_DONE] = true }
    }
}
