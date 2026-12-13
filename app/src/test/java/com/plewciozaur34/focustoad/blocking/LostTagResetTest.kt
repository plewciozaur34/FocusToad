package com.plewciozaur34.focustoad.blocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE

class LostTagResetTest {
    private val asked = Moment(wallMs = 1000 * HOUR, elapsedMs = 5 * HOUR, bootCount = 1)
    private val requested = ResetRequest(asked, clockWasAutomatic = true)

    /** [hours] after asking, with the phone never restarted and the clock left alone. */
    private fun after(hours: Long) = Moment(
        wallMs = asked.wallMs + hours * HOUR,
        elapsedMs = asked.elapsedMs + hours * HOUR,
        bootCount = 1
    )

    /** A moment after a restart: [clockHours] after asking, with the phone up for [upHours]. */
    private fun restarted(clockHours: Long, upHours: Long) = Moment(
        wallMs = asked.wallMs + clockHours * HOUR,
        elapsedMs = upHours * HOUR,
        bootCount = 2
    )

    @Test
    fun dueAfter24Hours() {
        assertFalse(isResetDue(requested, after(23), clockIsAutomatic = true))
        assertEquals(HOUR, resetRemainingMs(requested, after(23), clockIsAutomatic = true))
        assertTrue(isResetDue(requested, after(24), clockIsAutomatic = true))
        assertEquals(0L, resetRemainingMs(requested, after(30), clockIsAutomatic = true))
    }

    @Test
    fun neverDueWithoutARequest() {
        assertFalse(isResetDue(null, after(48), clockIsAutomatic = true))
    }

    @Test
    fun settingTheClockAheadDoesNotSkipTheWait() {
        val moved = after(1).copy(wallMs = asked.wallMs + 48 * HOUR)
        assertFalse(isResetDue(requested, moved, clockIsAutomatic = false))
        assertFalse(isResetDue(requested, moved, clockIsAutomatic = true))
    }

    @Test
    fun timeSwitchedOffCountsWithAnAutomaticClock() {
        assertTrue(isResetDue(requested, restarted(clockHours = 25, upHours = 0), clockIsAutomatic = true))
        assertEquals(
            4 * HOUR,
            resetRemainingMs(requested, restarted(clockHours = 20, upHours = 1), clockIsAutomatic = true)
        )
    }

    @Test
    fun clockSetByHandIsIgnoredAfterARestart() {
        val now = restarted(clockHours = 48, upHours = 1)
        assertFalse(isResetDue(requested, now, clockIsAutomatic = false))
        assertEquals(23 * HOUR, resetRemainingMs(requested, now, clockIsAutomatic = false))
    }

    @Test
    fun clockSetByHandWhenAskingIsNotTrustedAfterARestart() {
        // Asked with the clock set two days back, then back to automatic and restarted.
        val request = requested.copy(clockWasAutomatic = false)
        val now = restarted(clockHours = 48, upHours = 1)
        assertFalse(isResetDue(request, now, clockIsAutomatic = true))
        assertEquals(23 * HOUR, resetRemainingMs(request, now, clockIsAutomatic = true))
    }

    @Test
    fun runningFor24HoursSinceTheRestartIsEnough() {
        val now = restarted(clockHours = -10, upHours = 24)
        assertTrue(isResetDue(requested, now, clockIsAutomatic = false))
        assertTrue(isResetDue(requested, now, clockIsAutomatic = true))
    }

    @Test
    fun resetIsOnlyAskedForOnceWhileBlockingIsOn() {
        assertTrue(canRequestReset(nfcOn = true, request = null))
        assertFalse(canRequestReset(nfcOn = false, request = null))
        assertFalse(canRequestReset(nfcOn = true, request = requested))
    }

    @Test
    fun remainingTimeIsRoundedUp() {
        assertEquals(24 to 0, hoursAndMinutes(RESET_DELAY_MS - 1))
        assertEquals(0 to 1, hoursAndMinutes(1))
        assertEquals(1 to 30, hoursAndMinutes(90 * MINUTE))
    }
}
