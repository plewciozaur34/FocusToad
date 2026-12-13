package com.plewciozaur34.focustoad.blocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {
    private val nfcApps = setOf("com.example.video")

    @Test
    fun chosenAppIsBlockedWhileNfcIsOn() {
        assertEquals(BlockReason.NFC, blockReason("com.example.video", nfcOn = true, nfcApps, onBreak = false, resetDue = false))
    }

    @Test
    fun chosenAppIsAllowedWhileNfcIsOff() {
        assertNull(blockReason("com.example.video", nfcOn = false, nfcApps, onBreak = false, resetDue = false))
    }

    @Test
    fun otherAppIsAllowed() {
        assertNull(blockReason("com.example.maps", nfcOn = true, nfcApps, onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedWhenNoAppsAreChosen() {
        assertNull(blockReason("com.example.video", nfcOn = true, emptySet(), onBreak = false, resetDue = false))
    }

    @Test
    fun nothingIsBlockedDuringABreak() {
        assertNull(blockReason("com.example.video", nfcOn = true, nfcApps, onBreak = true, resetDue = false))
    }

    @Test
    fun nothingIsBlockedOnceALostTagResetIsDue() {
        assertNull(blockReason("com.example.video", nfcOn = true, nfcApps, onBreak = false, resetDue = true))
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
    fun breakLengthCanOnlyBeChangedWhileNfcIsOff() {
        assertFalse(canChangeBreakLength(nfcOn = true))
        assertTrue(canChangeBreakLength(nfcOn = false))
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
