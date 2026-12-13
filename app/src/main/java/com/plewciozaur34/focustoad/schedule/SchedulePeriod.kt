package com.plewciozaur34.focustoad.schedule

import java.time.DayOfWeek

/** The id of a period that has not been saved yet. */
const val NEW_PERIOD_ID = 0

/**
 * A time period that blocks [apps] on [days]. Times are minutes from midnight. If the end is earlier
 * than the start, the period runs overnight, and [days] are the days it starts on.
 */
data class SchedulePeriod(
    val id: Int = NEW_PERIOD_ID,
    val name: String = "",
    val days: Set<DayOfWeek> = emptySet(),
    val startMinutes: Int = 9 * 60,
    val endMinutes: Int = 17 * 60,
    val apps: Set<String> = emptySet(),
    val enabled: Boolean = true
) {
    val isOvernight: Boolean get() = endMinutes < startMinutes
}

/** Why a period cannot be saved yet. */
enum class PeriodProblem { NoDays, SameTimes, NoApps }

/**
 * Everything that still has to be fixed before [period] can be saved. Apps that have since been
 * uninstalled don't count. [installed] is null while the phone's apps are still loading.
 */
fun periodProblems(
    period: SchedulePeriod,
    installed: Set<String>? = null
): List<PeriodProblem> = buildList {
    if (period.days.isEmpty()) add(PeriodProblem.NoDays)
    if (period.startMinutes == period.endMinutes) add(PeriodProblem.SameTimes)
    if (period.apps.none { installed == null || it in installed }) add(PeriodProblem.NoApps)
}
