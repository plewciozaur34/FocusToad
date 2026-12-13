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
 * Why a blocked screen opened for [reason] is still right at [now], when the periods stop blocking
 * the app at [until]. Null means nothing blocks it any more.
 */
fun reasonAt(reason: BlockReason, until: LocalDateTime?, now: LocalDateTime): BlockReason? = when {
    until == null || now < until -> reason
    reason == BlockReason.SCHEDULE -> null
    else -> BlockReason.NFC
}

/** Whether anything is being blocked at [now], by the NFC tag or by a period. */
fun isBlockActive(nfcOn: Boolean, periods: List<SchedulePeriod>, now: LocalDateTime): Boolean =
    nfcOn || periods.any { isPeriodActive(it, now) }

/**
 * When the periods stop blocking [packageName], counting periods that overlap or follow straight
 * on from each other as one. Null if they leave no gap for over a week. Returns [now] if no period
 * is blocking the app.
 */
fun scheduleEnd(
    packageName: String,
    periods: List<SchedulePeriod>,
    now: LocalDateTime
): LocalDateTime? {
    val withApp = periods.filter { packageName in it.apps }
    var end = now
    while (end <= now.plusWeeks(1)) {
        end = withApp.mapNotNull { runningUntil(it, end) }.maxOrNull() ?: return end
    }
    return null
}

/**
 * What [draft], an edited copy of [saved], may be saved as while [saved] is blocking: the same
 * period, with any apps the draft adds.
 */
fun onlyStricter(saved: SchedulePeriod, draft: SchedulePeriod): SchedulePeriod =
    saved.copy(apps = saved.apps + draft.apps)
