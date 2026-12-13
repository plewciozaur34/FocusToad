package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.Duration
import java.time.LocalDateTime

/** How long before a block starts you are warned about it. */
const val WARNING_MINUTES = 5L

/** Apps that can be used now or before [start], and will be blocked from then on. */
data class UpcomingBlock(val start: LocalDateTime, val apps: Set<String>)

/**
 * The blocks to warn about at [now]: those the periods start within [WARNING_MINUTES]. Periods
 * starting at the same time count as one. An app that would be blocked anyway, by the NFC tag or by
 * a period still running just before the start, is left out. So is a start that an emergency break,
 * with [breakLeftMs] still to run, covers.
 */
fun upcomingBlocks(
    periods: List<SchedulePeriod>,
    now: LocalDateTime,
    nfcOn: Boolean,
    nfcApps: Set<String>,
    breakLeftMs: Long
): List<UpcomingBlock> {
    val breakEnd = now.plus(Duration.ofMillis(breakLeftMs))
    val byNfc = if (nfcOn) nfcApps else emptySet()
    return periods
        .mapNotNull { period ->
            val start = nextStart(period, now) ?: return@mapNotNull null
            if (start > now.plusMinutes(WARNING_MINUTES) || start < breakEnd) {
                return@mapNotNull null
            }
            val apps = period.apps - byNfc - scheduledApps(periods, start.minusMinutes(1))
            if (apps.isEmpty()) null else UpcomingBlock(start, apps)
        }
        .groupBy { it.start }
        .map { (start, blocks) -> UpcomingBlock(start, blocks.flatMap { it.apps }.toSet()) }
}

/** The next time [period] starts after [now], if that is today or tomorrow. */
private fun nextStart(period: SchedulePeriod, now: LocalDateTime): LocalDateTime? {
    if (!period.enabled) return null
    // Tomorrow too, for a start just after midnight.
    return listOf(now.toLocalDate(), now.toLocalDate().plusDays(1))
        .filter { it.dayOfWeek in period.days }
        .map { it.atStartOfDay().plusMinutes(period.startMinutes.toLong()) }
        .firstOrNull { it > now }
}
