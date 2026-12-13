package com.plewciozaur34.focustoad.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsTest {
    @Test
    fun nothingSavedGivesTheDefaults() {
        assertEquals(Settings(21 * 60, 7 * 60, 10), settingsFrom(null, null, null))
    }

    @Test
    fun savedValuesAreUsed() {
        assertEquals(Settings(0, 1439, 30), settingsFrom(0, 1439, 30))
    }

    @Test
    fun impossibleValuesGiveTheDefaults() {
        assertEquals(Settings(), settingsFrom(-1, 1440, 7))
    }
}
