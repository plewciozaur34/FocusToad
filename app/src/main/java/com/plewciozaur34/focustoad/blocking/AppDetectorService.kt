package com.plewciozaur34.focustoad.blocking

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.pm.PackageManager
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.plewciozaur34.focustoad.R

private const val TAG = "AppDetector"

/**
 * Notices which app is on the screen. Android starts it once it is turned on in the phone's
 * accessibility settings, and keeps it running while FocusToad is closed.
 */
class AppDetectorService : AccessibilityService() {
    private var openPackage: String? = null

    /** Called every time a new window appears: an app, but also a dialog or the keyboard. */
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: return
        // The keyboard or the notification shade appearing doesn't mean you left the app.
        if (!isAppScreen(packageName, className)) return
        // Moving around inside one app opens new windows too. Only a different app counts.
        if (packageName == openPackage) return
        openPackage = packageName

        Log.d(TAG, "Opened: $packageName")
        // Temporary, so detection can be checked on the phone. The blocked screen replaces it.
        Toast.makeText(this, getString(R.string.temp_app_opened, packageName), Toast.LENGTH_SHORT)
            .show()
    }

    /** Whether the window is a full screen of an app (an "activity"), not something on top of it. */
    private fun isAppScreen(packageName: String, className: String): Boolean =
        try {
            packageManager.getActivityInfo(
                ComponentName(packageName, className),
                PackageManager.ComponentInfoFlags.of(0)
            )
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

    /** Required by Android. There is nothing to interrupt, since the service never speaks. */
    override fun onInterrupt() = Unit
}
