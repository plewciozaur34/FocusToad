package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.limit.DailyLimit
import java.time.DayOfWeek

private const val WARNING_MS = WARNING_MINUTES * 60_000L
// The shortest wait between two reads of the time used, so a count that stops just before the
// warning (for example when the screen goes off) is not read over and over.
private const val MIN_CHECK_MS = 1000L

/**
 * The limits whose warning may be on the screen on [day]: they count today, and have more than
 * zero but at most [WARNING_MINUTES] left after their apps were used for [usedMsByApp].
 */
fun warnableLimits(
    limits: List<DailyLimit>,
    usedMsByApp: Map<String, Long>,
    day: DayOfWeek
): List<DailyLimit> = limits.filter {
    limitAppliesOn(it, day) && limitLeftMs(it, usedMsByApp) in 1..WARNING_MS
}

/**
 * The limits to warn about now, while [openPackage] is on the screen: the warnable ones (see
 * [warnableLimits]) that it is in. A limit only runs down while one of its apps is open.
 */
fun limitsToWarn(
    openPackage: String?,
    limits: List<DailyLimit>,
    usedMsByApp: Map<String, Long>,
    day: DayOfWeek
): List<DailyLimit> =
    if (openPackage == null) {
        emptyList()
    } else {
        warnableLimits(limits, usedMsByApp, day).filter { openPackage in it.apps }
    }

/**
 * How long to wait, while an app with [leftMs] of its limits left is open, before reading the used
 * time again: until the warning is due or the limit runs out, but at least a second and at most
 * [maxMs].
 */
fun nextLimitCheckMs(leftMs: Long, maxMs: Long): Long = when {
    leftMs <= 0 -> maxMs
    leftMs > WARNING_MS -> leftMs - WARNING_MS
    else -> leftMs
}.coerceIn(MIN_CHECK_MS, maxMs)

/** The whole minutes shown in a warning for [leftMs] left, rounded up: 4 min 30 s shows 5. */
fun warningMinutes(leftMs: Long): Int = ((leftMs + 59_999L) / 60_000L).toInt()
