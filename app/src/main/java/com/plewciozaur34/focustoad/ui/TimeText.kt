package com.plewciozaur34.focustoad.ui

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** A time of day written with 12 or 24 hours, following the phone's setting. */
fun formatTime(context: Context, time: LocalTime): String {
    val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
    return time.format(DateTimeFormatter.ofPattern(pattern))
}

/** [formatTime] for use on a screen. */
@Composable
fun timeText(time: LocalTime): String = formatTime(LocalContext.current, time)

/** The same, for a time counted in minutes from midnight. */
@Composable
fun timeText(minutes: Int): String = timeText(LocalTime.of(minutes / 60, minutes % 60))
