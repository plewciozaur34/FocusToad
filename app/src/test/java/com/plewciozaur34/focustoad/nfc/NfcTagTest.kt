package com.plewciozaur34.focustoad.nfc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NfcTagTest {
    private val tag = RegisteredTag(secret = "abc123", uid = "04a1b2c3")

    @Test
    fun firstTagCanBeRegisteredWhileBlockingIsOn() {
        assertTrue(canRegisterTag(hasTag = false, nfcOn = true))
    }

    @Test
    fun firstTagCanBeRegisteredWhileBlockingIsOff() {
        assertTrue(canRegisterTag(hasTag = false, nfcOn = false))
    }

    @Test
    fun tagCannotBeReplacedWhileBlockingIsOn() {
        assertFalse(canRegisterTag(hasTag = true, nfcOn = true))
    }

    @Test
    fun tagCanBeReplacedWhileBlockingIsOff() {
        assertTrue(canRegisterTag(hasTag = true, nfcOn = false))
    }

    @Test
    fun tagWithSameCodeAndSerialNumberMatches() {
        assertTrue(isRegisteredTag(tag, "abc123", "04a1b2c3"))
    }

    @Test
    fun tagWithOtherCodeDoesNotMatch() {
        assertFalse(isRegisteredTag(tag, "other", "04a1b2c3"))
    }

    @Test
    fun copiedCodeOnAnotherTagDoesNotMatch() {
        assertFalse(isRegisteredTag(tag, "abc123", "04ffffff"))
    }

    @Test
    fun tagWithoutCodeDoesNotMatch() {
        assertFalse(isRegisteredTag(tag, null, "04a1b2c3"))
    }

    @Test
    fun nothingMatchesWhenNoTagIsRegistered() {
        assertFalse(isRegisteredTag(null, "abc123", "04a1b2c3"))
        assertFalse(isRegisteredTag(null, null, "04a1b2c3"))
    }

    @Test
    fun tappingYourTagTurnsBlockingOn() {
        assertEquals(TapOutcome.TurnedOn, tapOutcome(tag, "abc123", "04a1b2c3", nfcOn = false))
    }

    @Test
    fun tappingYourTagTurnsBlockingOff() {
        assertEquals(TapOutcome.TurnedOff, tapOutcome(tag, "abc123", "04a1b2c3", nfcOn = true))
    }

    @Test
    fun tappingAnotherTagChangesNothing() {
        assertEquals(TapOutcome.NotYourTag, tapOutcome(tag, "other", "04a1b2c3", nfcOn = true))
        assertEquals(TapOutcome.NotYourTag, tapOutcome(tag, "abc123", "04ffffff", nfcOn = false))
        assertEquals(TapOutcome.NotYourTag, tapOutcome(null, "abc123", "04a1b2c3", nfcOn = false))
    }

    @Test
    fun newSecretIsThirtyTwoHexCharacters() {
        assertTrue(Regex("[0-9a-f]{32}").matches(newSecret()))
    }

    @Test
    fun newSecretsDiffer() {
        assertNotEquals(newSecret(), newSecret())
    }

    @Test
    fun bytesBecomeHexWithLeadingZeros() {
        assertEquals("000aff", byteArrayOf(0, 10, -1).toHex())
    }
}
