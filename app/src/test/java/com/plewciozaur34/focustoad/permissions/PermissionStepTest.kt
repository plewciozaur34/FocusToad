package com.plewciozaur34.focustoad.permissions

import com.plewciozaur34.focustoad.nfc.NfcAvailability
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionStepTest {
    @Test
    fun everythingIsMissingInOrder() {
        assertEquals(
            listOf(
                PermissionStep.Accessibility,
                PermissionStep.UsageAccess,
                PermissionStep.Notifications,
                PermissionStep.Nfc
            ),
            missingSteps(false, false, false, NfcAvailability.Off)
        )
    }

    @Test
    fun nothingIsMissingWhenAllIsAllowed() {
        assertEquals(
            emptyList<PermissionStep>(),
            missingSteps(true, true, true, NfcAvailability.Available)
        )
    }

    @Test
    fun onlyWhatIsNotAllowedIsListed() {
        assertEquals(
            listOf(PermissionStep.UsageAccess),
            missingSteps(true, false, true, NfcAvailability.Available)
        )
    }

    @Test
    fun phoneWithoutNfcIsNotAskedToSwitchItOn() {
        assertEquals(
            emptyList<PermissionStep>(),
            missingSteps(true, true, true, NfcAvailability.Missing)
        )
    }
}
