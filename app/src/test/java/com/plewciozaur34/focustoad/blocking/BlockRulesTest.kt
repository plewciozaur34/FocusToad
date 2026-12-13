package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {
    private val nfcApps = setOf("com.example.video")
    private val noPeriods = emptyList<SchedulePeriod>()

    // 14 December 2026 is a Monday.
    private val now = LocalDateTime.of(2026, 12, 14, 10, 0)
    private val periods = listOf(
        SchedulePeriod(days = setOf(DayOfWeek.MONDAY), apps = setOf("com.example.video"))
    )

    @Test
    fun chosenAppIsBlockedWhileNfcIsOn() {
        assertEquals(BlockReason.NFC, blockReason("com.example.video", nfcOn = true, nfcApps, noPeriods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun chosenAppIsAllowedWhileNfcIsOff() {
        assertNull(blockReason("com.example.video", nfcOn = false, nfcApps, noPeriods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun otherAppIsAllowed() {
        assertNull(blockReason("com.example.maps", nfcOn = true, nfcApps, noPeriods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedWhenNoAppsAreChosen() {
        assertNull(blockReason("com.example.video", nfcOn = true, emptySet(), noPeriods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedDuringABreak() {
        assertNull(blockReason("com.example.video", nfcOn = true, nfcApps, noPeriods, now, onBreak = true, resetDue = false))
    }

    @Test
    fun nothingIsBlockedOnceALostTagResetIsDue() {
        assertNull(blockReason("com.example.video", nfcOn = true, nfcApps, noPeriods, now, onBreak = false, resetDue = true))
    }

    @Test
    fun scheduledAppIsBlockedWithoutNfc() {
        assertEquals(BlockReason.SCHEDULE, blockReason("com.example.video", nfcOn = false, nfcApps, periods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun appBlockedByBothSaysSo() {
        assertEquals(BlockReason.NFC_AND_SCHEDULE, blockReason("com.example.video", nfcOn = true, nfcApps, periods, now, onBreak = false, resetDue = false))
    }

    @Test
    fun lostTagResetDoesNotLiftTheSchedule() {
        assertEquals(BlockReason.SCHEDULE, blockReason("com.example.video", nfcOn = true, nfcApps, periods, now, onBreak = false, resetDue = true))
    }

    @Test
    fun breakPausesTheScheduleToo() {
        assertNull(blockReason("com.example.video", nfcOn = false, nfcApps, periods, now, onBreak = true, resetDue = false))
    }

    @Test
    fun appCanBeAddedWhileNfcIsOn() {
        assertTrue(canChangeNfcApp(blocked = true, nfcOn = true))
    }

    @Test
    fun appCannotBeRemovedWhileNfcIsOn() {
        assertFalse(canChangeNfcApp(blocked = false, nfcOn = true))
    }

    @Test
    fun appCanBeAddedAndRemovedWhileNfcIsOff() {
        assertTrue(canChangeNfcApp(blocked = true, nfcOn = false))
        assertTrue(canChangeNfcApp(blocked = false, nfcOn = false))
    }

    @Test
    fun lockedAppCanBeTickedButNotUnticked() {
        assertFalse(canToggleApp("a", checked = true, lockedApps = setOf("a")))
        assertTrue(canToggleApp("a", checked = false, lockedApps = setOf("a")))
        assertTrue(canToggleApp("b", checked = true, lockedApps = setOf("a")))
    }

    @Test
    fun breakLengthCanOnlyBeChangedWhileNothingIsBlocked() {
        assertFalse(canChangeBreakLength(blockActive = true))
        assertTrue(canChangeBreakLength(blockActive = false))
    }

    @Test
    fun sameAppRightAfterIsNotShownAgain() {
        assertFalse(shouldShowBlockedScreen("a", lastShownPackage = "a", lastShownAtMs = 5000, nowMs = 5400))
    }

    @Test
    fun sameAppAfterTheWindowIsShownAgain() {
        assertTrue(shouldShowBlockedScreen("a", lastShownPackage = "a", lastShownAtMs = 5000, nowMs = 6000))
    }

    @Test
    fun differentAppRightAfterIsShown() {
        assertTrue(shouldShowBlockedScreen("b", lastShownPackage = "a", lastShownAtMs = 5000, nowMs = 5100))
    }

    @Test
    fun firstBlockIsShown() {
        assertTrue(shouldShowBlockedScreen("a", lastShownPackage = null, lastShownAtMs = 0, nowMs = 10))
    }
}
