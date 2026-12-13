package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.plewciozaur34.focustoad.R
import java.time.DayOfWeek

/** A weekday's short name, for example "Mon". */
@Composable
fun dayName(day: DayOfWeek): String = stringArrayResource(R.array.day_names)[day.ordinal]

/** The chosen weekdays in one line, Monday first. */
@Composable
fun daysText(days: Set<DayOfWeek>): String {
    if (days.size == DayOfWeek.entries.size) return stringResource(R.string.schedule_every_day)
    val names = stringArrayResource(R.array.day_names)
    return days.sorted().joinToString { names[it.ordinal] }
}
