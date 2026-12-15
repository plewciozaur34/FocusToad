package com.plewciozaur34.focustoad.limit

import java.time.DayOfWeek

/** The id of a limit that has not been saved yet. */
const val NEW_LIMIT_ID = 0

/** The shortest and longest time a limit can allow, and the step it is changed in, in minutes. */
const val LIMIT_MIN_MINUTES = 5
const val LIMIT_MAX_MINUTES = 12 * 60
const val LIMIT_STEP_MINUTES = 5

/**
 * A daily limit: on [days], [apps] may be used for [minutes] in total, shared between them. A single
 * app is a group of one.
 */
data class DailyLimit(
    val id: Int = NEW_LIMIT_ID,
    val name: String = "",
    val days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val minutes: Int = 30,
    val apps: Set<String> = emptySet(),
    val enabled: Boolean = true
)

/** Why a limit cannot be saved yet. */
enum class LimitProblem { NoDays, NoApps }

/**
 * Everything that still has to be fixed before [limit] can be saved. Apps that have since been
 * uninstalled don't count. [installed] is null while the phone's apps are still loading.
 */
fun limitProblems(limit: DailyLimit, installed: Set<String>? = null): List<LimitProblem> =
    buildList {
        if (limit.days.isEmpty()) add(LimitProblem.NoDays)
        if (limit.apps.none { installed == null || it in installed }) add(LimitProblem.NoApps)
    }

/**
 * [minutes] changed by [change], kept between the shortest allowed time and [max], and on a
 * 5-minute step.
 */
fun stepLimitMinutes(minutes: Int, change: Int, max: Int = LIMIT_MAX_MINUTES): Int {
    val stepped = (minutes + change) / LIMIT_STEP_MINUTES * LIMIT_STEP_MINUTES
    return stepped.coerceIn(LIMIT_MIN_MINUTES, max.coerceAtLeast(LIMIT_MIN_MINUTES))
}
