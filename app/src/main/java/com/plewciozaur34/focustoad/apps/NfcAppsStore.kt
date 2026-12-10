package com.plewciozaur34.focustoad.apps

import android.content.Context
import androidx.core.content.edit

private const val FILE_NAME = "nfc"
private const val KEY_APPS = "blocked_apps"

/** Saves which apps the NFC tag blocks, as a set of package names. */
class NfcAppsStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun load(): Set<String> =
        // Copied, because Android does not allow changing the set it returns.
        preferences.getStringSet(KEY_APPS, emptySet()).orEmpty().toSet()

    fun save(packageNames: Set<String>) {
        preferences.edit { putStringSet(KEY_APPS, packageNames) }
    }
}
