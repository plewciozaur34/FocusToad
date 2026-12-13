package com.plewciozaur34.focustoad.permissions

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.plewciozaur34.focustoad.blocking.AppDetectorService

/** Whether FocusToad's accessibility service is turned on in the phone's settings. */
fun isAccessibilityOn(context: Context): Boolean =
    context.getSystemService(AccessibilityManager::class.java)
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any {
            val service = it.resolveInfo.serviceInfo
            service.packageName == context.packageName &&
                service.name == AppDetectorService::class.java.name
        }

/** Whether FocusToad may read how long apps were used. */
fun isUsageAccessAllowed(context: Context): Boolean {
    val mode = context.getSystemService(AppOpsManager::class.java).unsafeCheckOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    )
    // "Default" means the switch was never touched, so the permission itself decides.
    return mode == AppOpsManager.MODE_ALLOWED ||
        (mode == AppOpsManager.MODE_DEFAULT &&
            context.checkSelfPermission(Manifest.permission.PACKAGE_USAGE_STATS) ==
            PackageManager.PERMISSION_GRANTED)
}

fun areNotificationsOn(context: Context): Boolean =
    context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

/** The page of the phone's settings where [step] is allowed or switched on. */
fun settingsIntent(context: Context, step: PermissionStep): Intent = when (step) {
    PermissionStep.Accessibility -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    PermissionStep.UsageAccess -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    PermissionStep.Notifications -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    PermissionStep.Nfc -> Intent(Settings.ACTION_NFC_SETTINGS)
}
