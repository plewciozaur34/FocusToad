package com.plewciozaur34.focustoad.permissions

import com.plewciozaur34.focustoad.nfc.NfcAvailability

/** Something FocusToad needs you to allow or switch on, in the order the walkthrough asks. */
enum class PermissionStep { Accessibility, UsageAccess, Notifications, Nfc }

/** The steps still to be done. A phone without NFC is not asked to switch it on. */
fun missingSteps(
    accessibilityOn: Boolean,
    usageAccessAllowed: Boolean,
    notificationsOn: Boolean,
    nfc: NfcAvailability
): List<PermissionStep> = listOfNotNull(
    PermissionStep.Accessibility.takeUnless { accessibilityOn },
    PermissionStep.UsageAccess.takeUnless { usageAccessAllowed },
    PermissionStep.Notifications.takeUnless { notificationsOn },
    PermissionStep.Nfc.takeIf { nfc == NfcAvailability.Off }
)
