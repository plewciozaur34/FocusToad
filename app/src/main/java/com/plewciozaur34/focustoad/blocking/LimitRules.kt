package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.limit.DailyLimit
import java.time.DayOfWeek

private const val MS_PER_MINUTE = 60_000L

/** Whether [limit] counts on [day]: it is switched on and [day] is one of its days. */
fun limitAppliesOn(limit: DailyLimit, day: DayOfWeek): Boolean = limit.enabled && day in limit.days

/** How long [limit]'s apps were used today, together, in milliseconds. */
private fun usedMs(limit: DailyLimit, usedMsByApp: Map<String, Long>): Long =
    limit.apps.sumOf { usedMsByApp[it] ?: 0L }

/**
 * The whole minutes [limit]'s apps were used today, together, from [usedMsByApp]: how long each app
 * was in front since midnight.
 */
fun usedMinutes(limit: DailyLimit, usedMsByApp: Map<String, Long>): Int =
    (usedMs(limit, usedMsByApp) / MS_PER_MINUTE).toInt()

/** Whether [limit]'s time has run out on [day], after its apps were used for [usedMsByApp]. */
fun isLimitReached(limit: DailyLimit, usedMsByApp: Map<String, Long>, day: DayOfWeek): Boolean =
    limitAppliesOn(limit, day) && usedMs(limit, usedMsByApp) >= limit.minutes * MS_PER_MINUTE

/** Every app whose limit, or one of whose limits, has run out on [day]. */
fun limitedApps(
    limits: List<DailyLimit>,
    usedMsByApp: Map<String, Long>,
    day: DayOfWeek
): Set<String> =
    limits.filter { isLimitReached(it, usedMsByApp, day) }.flatMap { it.apps }.toSet()

/** How long [limit]'s apps can still be used today, together. Zero or less once it has run out. */
fun limitLeftMs(limit: DailyLimit, usedMsByApp: Map<String, Long>): Long =
    limit.minutes * MS_PER_MINUTE - usedMs(limit, usedMsByApp)

/**
 * How long [packageName] can still be used on [day], in milliseconds: the least time left of the
 * limits it is in. Zero or less once one has run out. Null if no limit counts for it on [day].
 */
fun limitTimeLeftMs(
    packageName: String,
    limits: List<DailyLimit>,
    usedMsByApp: Map<String, Long>,
    day: DayOfWeek
): Long? = limits
    .filter { limitAppliesOn(it, day) && packageName in it.apps }
    .minOfOrNull { limitLeftMs(it, usedMsByApp) }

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
