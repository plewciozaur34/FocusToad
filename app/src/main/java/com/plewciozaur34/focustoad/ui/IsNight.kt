package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.settings.isNight
import kotlinx.coroutines.delay
import java.time.LocalTime

private const val MS_PER_MINUTE = 60_000L

/**
 * Whether it is night right now, going by the times in [settings]. While the screen is showing,
 * it checks the clock again each new minute, and straight away when the screen comes back.
 */
@Composable
fun rememberIsNight(settings: Settings): Boolean {
    var time by remember { mutableStateOf(LocalTime.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                time = LocalTime.now()
                delay(MS_PER_MINUTE - System.currentTimeMillis() % MS_PER_MINUTE)
            }
        }
    }
    return isNight(time.hour * 60 + time.minute, settings.nightStart, settings.nightEnd)
}
