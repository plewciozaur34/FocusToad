package com.plewciozaur34.focustoad.blocking

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * A point in time, read in three ways: the clock ([wallMs], milliseconds since 1970), the time
 * since the phone started ([elapsedMs]) and how many times it has started ([bootCount]).
 * The clock can be changed in the phone's settings; the other two cannot.
 */
data class Moment(val wallMs: Long, val elapsedMs: Long, val bootCount: Int)

/** The last emergency break taken. */
data class EmergencyBreak(val start: Moment, val durationMs: Long)

/** What can be done with the emergency break right now. */
sealed interface BreakStatus {
    data object Available : BreakStatus
    data class Running(val remainingMs: Long) : BreakStatus
    data object Used : BreakStatus
}

/**
 * Whether all blocks are paused at [now]. It is timed by how long the phone has been running, so
 * changing the clock cannot stretch or replay it. Restarting the phone ends it.
 */
fun isOnBreak(lastBreak: EmergencyBreak?, now: Moment): Boolean =
    lastBreak != null &&
        now.bootCount == lastBreak.start.bootCount &&
        now.elapsedMs - lastBreak.start.elapsedMs in 0 until lastBreak.durationMs

/** How long the break still pauses the blocks, or 0 if it is not running. */
fun breakLeftMs(lastBreak: EmergencyBreak?, now: Moment): Long =
    if (lastBreak != null && isOnBreak(lastBreak, now)) {
        lastBreak.durationMs - (now.elapsedMs - lastBreak.start.elapsedMs)
    } else {
        0
    }

/** One break a day: after it, the next one is available from midnight in [zone]. */
fun breakStatus(lastBreak: EmergencyBreak?, now: Moment, zone: ZoneId): BreakStatus = when {
    lastBreak == null -> BreakStatus.Available
    isOnBreak(lastBreak, now) -> BreakStatus.Running(breakLeftMs(lastBreak, now))
    dayOf(lastBreak.start.wallMs, zone) < dayOf(now.wallMs, zone) -> BreakStatus.Available
    else -> BreakStatus.Used
}

/**
 * Whether the break is shown on the NFC tab. It is hidden when there is nothing to pause, so
 * today's break cannot be wasted.
 */
fun showsBreak(status: BreakStatus, blockActive: Boolean): Boolean =
    blockActive || status is BreakStatus.Running

/** Whether a break can be started now. */
fun canStartBreak(status: BreakStatus, blockActive: Boolean): Boolean =
    blockActive && status == BreakStatus.Available

private fun dayOf(timeMs: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(timeMs).atZone(zone).toLocalDate()
