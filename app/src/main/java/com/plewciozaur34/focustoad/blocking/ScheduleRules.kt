package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * When the run of [period] that is going on at [at] ends, or null if the period is not blocking
 * then. A run includes its start time but not its end time.
 */
private fun runningUntil(period: SchedulePeriod, at: LocalDateTime): LocalDateTime? {
    if (!period.enabled) return null
    // A run that started today, or an overnight one that started yesterday.
    for (startDay in listOf(at.toLocalDate(), at.toLocalDate().minusDays(1))) {
        if (startDay.dayOfWeek !in period.days) continue
        val start = startDay.atMinutes(period.startMinutes)
        val endDay = if (period.isOvernight) startDay.plusDays(1) else startDay
        val end = endDay.atMinutes(period.endMinutes)
        if (at >= start && at < end) return end
    }
    return null
}

private fun LocalDate.atMinutes(minutes: Int): LocalDateTime =
    atStartOfDay().plusMinutes(minutes.toLong())

/** Whether [period] is blocking its apps at [now]. */
fun isPeriodActive(period: SchedulePeriod, now: LocalDateTime): Boolean =
    runningUntil(period, now) != null

/** Every app that some period blocks at [now]. */
fun scheduledApps(periods: List<SchedulePeriod>, now: LocalDateTime): Set<String> =
    periods.filter { isPeriodActive(it, now) }.flatMap { it.apps }.toSet()

/**
 * Whether the app on the screen, [foreground], has to be covered because a period has just started
 * blocking it. [before] and [current] are the apps the periods blocked a moment ago and block now.
 * False while it stays blocked, so the blocked screen is not brought up over and over.
 */
fun hasJustBeenBlocked(foreground: String, before: Set<String>, current: Set<String>): Boolean =
    foreground in current && foreground !in before

/**
 * Which of [reasons], the rules a blocked screen was opened for, still block the app at [now]. The
 * periods stop blocking it at [scheduleUntil], or never if that is null. A daily limit stops at
 * [limitUntil]. The NFC tag only stops when it is tapped, which closes the screen anyway.
 */
fun reasonsAt(
    reasons: Set<BlockReason>,
    scheduleUntil: LocalDateTime?,
    limitUntil: LocalDateTime?,
    now: LocalDateTime
): Set<BlockReason> = reasons.filterTo(mutableSetOf()) {
    when (it) {
        BlockReason.NFC -> true
        BlockReason.SCHEDULE -> scheduleUntil == null || now < scheduleUntil
        BlockReason.LIMIT -> limitUntil != null && now < limitUntil
    }
}

/**
 * Whether anything is being blocked at [now]: by the NFC tag, by a period, or by a daily limit that
 * has run out ([limitReached]).
 */
fun isBlockActive(
    nfcOn: Boolean,
    periods: List<SchedulePeriod>,
    now: LocalDateTime,
    limitReached: Boolean
): Boolean = nfcOn || limitReached || periods.any { isPeriodActive(it, now) }

/**
 * When the periods stop blocking [packageName], counting periods that overlap or follow straight
 * on from each other as one. Null if they leave no gap for over a week. Returns [now] if no period
 * is blocking the app.
 */
fun scheduleEnd(
    packageName: String,
    periods: List<SchedulePeriod>,
    now: LocalDateTime
): LocalDateTime? = blockEnd(packageName, periods, limitUntil = null, now)

/**
 * When [packageName] can be used again, if the NFC tag is left aside: when neither the periods
 * nor a daily limit that runs out until [limitUntil] block it. Blocks that overlap or follow
 * straight on from each other count as one. Null if they leave no gap for over a week. Returns
 * [now] if nothing blocks the app.
 */
fun blockEnd(
    packageName: String,
    periods: List<SchedulePeriod>,
    limitUntil: LocalDateTime?,
    now: LocalDateTime
): LocalDateTime? {
    val withApp = periods.filter { packageName in it.apps }
    var end = now
    while (end <= now.plusWeeks(1)) {
        val byLimit = limitUntil?.takeIf { end < it }
        end = (withApp.mapNotNull { runningUntil(it, end) } + listOfNotNull(byLimit)).maxOrNull()
            ?: return end
    }
    return null
}

/**
 * What [draft], an edited copy of [saved], may be saved as while [saved] is blocking: the same
 * period, with any apps the draft adds.
 */
fun onlyStricter(saved: SchedulePeriod, draft: SchedulePeriod): SchedulePeriod =
    saved.copy(apps = saved.apps + draft.apps)
