package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.plewciozaur34.focustoad.limit.DailyLimit
import java.time.DayOfWeek

/** Keeps the limit being edited, or none, when the phone is rotated. */
val LimitSaver: Saver<DailyLimit?, Any> = listSaver(
    save = { limit ->
        if (limit == null) emptyList()
        else listOf<Any>(
            limit.id,
            limit.name,
            ArrayList(limit.days.map { it.value }),
            limit.minutes,
            ArrayList(limit.apps),
            limit.enabled
        )
    },
    restore = { saved ->
        DailyLimit(
            id = saved[0] as Int,
            name = saved[1] as String,
            days = (saved[2] as List<*>).map { DayOfWeek.of(it as Int) }.toSet(),
            minutes = saved[3] as Int,
            apps = (saved[4] as List<*>).map { it as String }.toSet(),
            enabled = saved[5] as Boolean
        )
    }
)
