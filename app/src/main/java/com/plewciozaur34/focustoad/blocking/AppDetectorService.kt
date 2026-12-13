package com.plewciozaur34.focustoad.blocking

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import com.plewciozaur34.focustoad.schedule.ScheduleStore
import java.io.IOException
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private const val TAG = "AppDetector"
private const val BREAK_CHECK_MS = 1000L
private const val RESET_CHECK_MS = 60_000L
private const val SCHEDULE_CHECK_MS = 1000L

/**
 * Notices which app is on the screen, and covers it with the blocked screen if it is blocked.
 * Android starts it once it is turned on in the phone's accessibility settings, and keeps it
 * running while FocusToad is closed.
 */
class AppDetectorService : AccessibilityService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var nfcApps: Set<String> = emptySet()
    private var nfcOn = false
    private var lastBreak: EmergencyBreak? = null
    private var resetRequest: ResetRequest? = null
    private var periods: List<SchedulePeriod> = emptyList()
    // The app on the screen, so it can be blocked when a period starts or a break ends while
    // it is open.
    private var foregroundPackage: String? = null
    private var lastShownPackage: String? = null
    private var lastShownAtMs = 0L
    private val warnings by lazy { WarningNotifier(this) }

    /** Called once Android has started the service. */
    override fun onServiceConnected() {
        val store = NfcAppsStore(this)
        val breakStore = BreakStore(this)
        val scheduleStore = ScheduleStore(this)
        // Read once right away, so an app that is already open when the service starts
        // (for example after a restart) is not let through while the list loads.
        try {
            runBlocking {
                nfcApps = store.apps.first()
                nfcOn = store.isOn.first()
                lastBreak = breakStore.lastBreak.first()
                resetRequest = store.resetRequest.first()
                periods = scheduleStore.periods.first()
            }
        } catch (e: IOException) {
            Log.w(TAG, "Could not read the saved blocks", e)
        }
        // Keeps both up to date while apps are ticked and unticked, and blocking is switched.
        scope.launch {
            try {
                store.apps.collect { nfcApps = it }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped reading the chosen apps", e)
            }
        }
        scope.launch {
            try {
                store.isOn.collect { nfcOn = it }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped reading the on/off state", e)
            }
        }
        scope.launch {
            try {
                // collectLatest starts the watching over when the periods change.
                scheduleStore.periods.collectLatest { saved ->
                    periods = saved
                    // Also here, to take away the warning for a period just switched off.
                    updateWarnings()
                    if (saved.none { it.enabled }) return@collectLatest
                    var before = scheduledApps(saved, LocalDateTime.now())
                    while (true) {
                        delay(SCHEDULE_CHECK_MS)
                        val current = scheduledApps(saved, LocalDateTime.now())
                        foregroundPackage?.takeIf { hasJustBeenBlocked(it, before, current) }
                            ?.let(::blockIfNeeded)
                        before = current
                        updateWarnings()
                    }
                }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped reading the schedule", e)
            }
        }
        scope.launch {
            try {
                // collectLatest stops the waiting below if the reset is cancelled or done.
                store.resetRequest.collectLatest { requested ->
                    resetRequest = requested
                    if (requested == null) return@collectLatest
                    while (true) {
                        if (resetIsDue(requested)) store.applyDueReset()
                        delay(RESET_CHECK_MS)
                    }
                }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped watching the lost-tag reset", e)
            }
        }
        scope.launch {
            try {
                // collectLatest stops the waiting below if the break is changed meanwhile.
                breakStore.lastBreak.collectLatest { saved ->
                    lastBreak = saved
                    if (!isOnBreak(saved, currentMoment(this@AppDetectorService))) return@collectLatest
                    // Checks often instead of sleeping until the end, because a single
                    // long wait does not count the time the phone is asleep.
                    while (isOnBreak(saved, currentMoment(this@AppDetectorService))) delay(BREAK_CHECK_MS)
                    foregroundPackage?.let(::blockIfNeeded)
                }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped reading the emergency break", e)
            }
        }
    }

    /** Called every time a new window appears: an app, but also a dialog or the keyboard. */
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: return
        // The keyboard or the notification shade appearing doesn't mean you left the app.
        if (!isAppScreen(packageName, className)) return

        foregroundPackage = packageName
        blockIfNeeded(packageName)
    }

    /** Shows the blocked screen if [packageName] is blocked right now. */
    private fun blockIfNeeded(packageName: String) {
        val onBreak = isOnBreak(lastBreak, currentMoment(this))
        val resetDue = resetIsDue(resetRequest)
        val time = LocalDateTime.now()
        val reason = blockReason(packageName, nfcOn, nfcApps, periods, time, onBreak, resetDue)
            ?: return
        val now = SystemClock.elapsedRealtime()
        if (!shouldShowBlockedScreen(packageName, lastShownPackage, lastShownAtMs, now)) return
        lastShownPackage = packageName
        lastShownAtMs = now
        val until =
            if (reason == BlockReason.NFC) null else scheduleEnd(packageName, periods, time)
        startActivity(BlockedActivity.intent(this, reason, until))
    }

    /** Warns about the periods that are about to start. */
    private fun updateWarnings() {
        warnings.update(
            upcomingBlocks(
                periods,
                LocalDateTime.now(),
                nfcOn = nfcOn && !resetIsDue(resetRequest),
                nfcApps = nfcApps,
                breakLeftMs = breakLeftMs(lastBreak, currentMoment(this))
            )
        )
    }

    private fun resetIsDue(requested: ResetRequest?): Boolean =
        isResetDue(requested, currentMoment(this), isClockAutomatic(this))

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

    override fun onDestroy() {
        scope.cancel()
        // Switched off, the service blocks nothing, so a warning would be wrong.
        warnings.update(emptyList())
        super.onDestroy()
    }
}
