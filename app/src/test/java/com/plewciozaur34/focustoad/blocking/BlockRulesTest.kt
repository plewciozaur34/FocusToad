package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {
    private val nfcApps = setOf("com.example.video")
    private val noPeriods = emptyList<SchedulePeriod>()
    private val noLimits = emptySet<String>()

    private fun assertNothing(reasons: Set<BlockReason>) = assertEquals(emptySet<BlockReason>(), reasons)

    // 14 December 2026 is a Monday.
    private val now = LocalDateTime.of(2026, 12, 14, 10, 0)
    private val periods = listOf(
        SchedulePeriod(days = setOf(DayOfWeek.MONDAY), apps = setOf("com.example.video"))
    )

    @Test
    fun chosenAppIsBlockedWhileNfcIsOn() {
        assertEquals(setOf(BlockReason.NFC), blockReasons("com.example.video", nfcOn = true, nfcApps, noPeriods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun chosenAppIsAllowedWhileNfcIsOff() {
        assertNothing(blockReasons("com.example.video", nfcOn = false, nfcApps, noPeriods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun otherAppIsAllowed() {
        assertNothing(blockReasons("com.example.maps", nfcOn = true, nfcApps, noPeriods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedWhenNoAppsAreChosen() {
        assertNothing(blockReasons("com.example.video", nfcOn = true, emptySet(), noPeriods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedDuringABreak() {
        assertNothing(blockReasons("com.example.video", nfcOn = true, nfcApps, noPeriods, noLimits, now, onBreak = true, resetDue = false))
    }

    @Test
    fun nothingIsBlockedOnceALostTagResetIsDue() {
        assertNothing(blockReasons("com.example.video", nfcOn = true, nfcApps, noPeriods, noLimits, now, onBreak = false, resetDue = true))
    }

    @Test
    fun scheduledAppIsBlockedWithoutNfc() {
        assertEquals(setOf(BlockReason.SCHEDULE), blockReasons("com.example.video", nfcOn = false, nfcApps, periods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun appBlockedByBothSaysSo() {
        assertEquals(setOf(BlockReason.NFC, BlockReason.SCHEDULE), blockReasons("com.example.video", nfcOn = true, nfcApps, periods, noLimits, now, onBreak = false, resetDue = false))
    }

    @Test
    fun lostTagResetDoesNotLiftTheSchedule() {
        assertEquals(setOf(BlockReason.SCHEDULE), blockReasons("com.example.video", nfcOn = true, nfcApps, periods, noLimits, now, onBreak = false, resetDue = true))
    }

    @Test
    fun breakPausesTheScheduleToo() {
        assertNothing(blockReasons("com.example.video", nfcOn = false, nfcApps, periods, noLimits, now, onBreak = true, resetDue = false))
    }

    @Test
    fun appWhoseLimitRanOutIsBlocked() {
        assertEquals(setOf(BlockReason.LIMIT), blockReasons("com.example.video", nfcOn = false, nfcApps, noPeriods, setOf("com.example.video"), now, onBreak = false, resetDue = false))
    }

    @Test
    fun everyRuleThatBlocksIsNamed() {
        assertEquals(BlockReason.entries.toSet(), blockReasons("com.example.video", nfcOn = true, nfcApps, periods, setOf("com.example.video"), now, onBreak = false, resetDue = false))
    }

    @Test
    fun breakPausesARunOutLimitToo() {
        assertNothing(blockReasons("com.example.video", nfcOn = false, nfcApps, noPeriods, setOf("com.example.video"), now, onBreak = true, resetDue = false))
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
