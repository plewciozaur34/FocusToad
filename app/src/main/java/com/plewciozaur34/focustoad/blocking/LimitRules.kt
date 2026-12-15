package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.limit.DailyLimit
import java.time.DayOfWeek

private const val MS_PER_MINUTE = 60_000L

/** Whether [limit] counts on [day]: it is switched on and [day] is one of its days. */
fun limitAppliesOn(limit: DailyLimit, day: DayOfWeek): Boolean = limit.enabled && day in limit.days

/**
 * The whole minutes [limit]'s apps were used today, together, from [usedMsByApp]: how long each app
 * was in front since midnight.
 */
fun usedMinutes(limit: DailyLimit, usedMsByApp: Map<String, Long>): Int =
    (limit.apps.sumOf { usedMsByApp[it] ?: 0L } / MS_PER_MINUTE).toInt()

/**
 * What [draft], an edited copy of [saved], may be saved as while [saved] is locked because its time
 * has run out today: the same limit, with any apps and days the draft adds, and a time that can
 * only go down.
 */
fun onlyStricter(saved: DailyLimit, draft: DailyLimit): DailyLimit = saved.copy(
    apps = saved.apps + draft.apps,
    days = saved.days + draft.days,
    minutes = minOf(saved.minutes, draft.minutes)
)
