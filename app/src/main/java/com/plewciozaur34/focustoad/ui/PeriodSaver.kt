package com.plewciozaur34.focustoad.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.DayOfWeek

/** Keeps the period being edited, or none, when the phone is rotated. */
val PeriodSaver: Saver<SchedulePeriod?, Any> = listSaver(
    save = { period ->
        if (period == null) emptyList()
        else listOf<Any>(
            period.id,
            period.name,
            ArrayList(period.days.map { it.value }),
            period.startMinutes,
            period.endMinutes,
            ArrayList(period.apps),
            period.enabled
        )
    },
    restore = { saved ->
        SchedulePeriod(
            id = saved[0] as Int,
            name = saved[1] as String,
            days = (saved[2] as List<*>).map { DayOfWeek.of(it as Int) }.toSet(),
            startMinutes = saved[3] as Int,
            endMinutes = saved[4] as Int,
            apps = (saved[5] as List<*>).map { it as String }.toSet(),
            enabled = saved[6] as Boolean
        )
    }
)
