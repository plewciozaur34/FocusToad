package com.plewciozaur34.focustoad.blocking

/** How long after asking for it a lost-tag reset turns NFC blocking off. */
const val RESET_DELAY_MS = 24 * 60 * 60_000L

/** A waiting reset: when it was asked for, and whether the phone set its clock itself then. */
data class ResetRequest(val at: Moment, val clockWasAutomatic: Boolean)

/**
 * Whether the time since [request] has to be counted from the last restart of the phone, because
 * the clock was set by hand when asking or is now, so it cannot say how long the phone was off.
 */
fun countsFromRestart(request: ResetRequest, now: Moment, clockIsAutomatic: Boolean): Boolean =
    now.bootCount != request.at.bootCount && !(request.clockWasAutomatic && clockIsAutomatic)

/**
 * How much longer [request] has to wait, or 0 once it is due.
 *
 * Until the phone restarts, only the time since it started is counted, so changing the clock does
 * nothing. After a restart the clock is used too, to include the time the phone was off, but only
 * if the phone set it itself when asking and does now ([clockIsAutomatic]). Without that, the wait
 * is counted from the restart.
 */
fun resetRemainingMs(request: ResetRequest, now: Moment, clockIsAutomatic: Boolean): Long {
    val remaining = if (now.bootCount == request.at.bootCount) {
        RESET_DELAY_MS - (now.elapsedMs - request.at.elapsedMs)
    } else {
        val byRunningTime = RESET_DELAY_MS - now.elapsedMs
        val byClock = RESET_DELAY_MS - (now.wallMs - request.at.wallMs)
        if (countsFromRestart(request, now, clockIsAutomatic)) byRunningTime
        else minOf(byRunningTime, byClock)
    }
    return remaining.coerceAtLeast(0)
}

/** Whether [request] should turn NFC blocking off. Null means none was. */
fun isResetDue(request: ResetRequest?, now: Moment, clockIsAutomatic: Boolean): Boolean =
    request != null && resetRemainingMs(request, now, clockIsAutomatic) == 0L

/** A reset can be asked for while NFC blocking is on. Asking again does not start the wait over. */
fun canRequestReset(nfcOn: Boolean, request: ResetRequest?): Boolean = nfcOn && request == null

/** [ms] as whole hours and minutes, rounded up so that it never shows 0 while still waiting. */
fun hoursAndMinutes(ms: Long): Pair<Int, Int> {
    val minutes = ((ms + 59_999) / 60_000).toInt()
    return minutes / 60 to minutes % 60
}
