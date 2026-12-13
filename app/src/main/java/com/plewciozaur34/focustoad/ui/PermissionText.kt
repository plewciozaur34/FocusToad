package com.plewciozaur34.focustoad.ui

import androidx.annotation.StringRes
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.permissions.PermissionStep

/** The name of a walkthrough step, also used on the NFC tab. */
@StringRes
fun PermissionStep.title(): Int = when (this) {
    PermissionStep.Accessibility -> R.string.permission_accessibility_title
    PermissionStep.UsageAccess -> R.string.permission_usage_title
    PermissionStep.Notifications -> R.string.permission_notifications_title
    PermissionStep.Nfc -> R.string.permission_nfc_title
}
