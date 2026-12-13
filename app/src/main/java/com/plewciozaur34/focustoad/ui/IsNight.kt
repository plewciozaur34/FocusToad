package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.Composable
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.settings.isNight

/**
 * Whether it is night right now, going by the times in [settings]. While the screen is showing,
 * it checks the clock again each new minute, and straight away when the screen comes back.
 */
@Composable
fun rememberIsNight(settings: Settings): Boolean {
    val time = rememberNow()
    return isNight(time.hour * 60 + time.minute, settings.nightStart, settings.nightEnd)
}
