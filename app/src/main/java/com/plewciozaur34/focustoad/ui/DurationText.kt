package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.plewciozaur34.focustoad.R

/** A length of time in minutes, written as hours and minutes, for example "1 h 30 min". */
@Composable
fun durationText(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.duration_minutes, rest)
        rest == 0 -> stringResource(R.string.duration_hours, hours)
        else -> stringResource(R.string.duration_hours_minutes, hours, rest)
    }
}
