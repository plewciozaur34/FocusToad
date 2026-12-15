package com.plewciozaur34.focustoad.blocking

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.limit.DailyLimit
import com.plewciozaur34.focustoad.limit.LimitStore
import com.plewciozaur34.focustoad.limit.readUsedToday
import com.plewciozaur34.focustoad.permissions.isUsageAccessAllowed
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import com.plewciozaur34.focustoad.schedule.ScheduleStore
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
// The longest wait between two reads of the time used, while a limited app is open. Also catches
// a phone that slept meanwhile.
private const val LIMIT_CHECK_MS = 60_000L

/** How long each app was used on [date], as last read. */
private data class UsedOn(val date: LocalDate, val msByApp: Map<String, Long>)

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
    private var limits: List<DailyLimit> = emptyList()
    private var usedToday: UsedOn? = null
    // Counts down the time left for the app on the screen, while it has a limit.
    private var limitWatch: Job? = null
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
        val limitStore = LimitStore(this)
        // Read once right away, so an app that is already open when the service starts
        // (for example after a restart) is not let through while the list loads.
        try {
            runBlocking {
                nfcApps = store.apps.first()
                nfcOn = store.isOn.first()
                lastBreak = breakStore.lastBreak.first()
                resetRequest = store.resetRequest.first()
                periods = scheduleStore.periods.first()
                limits = limitStore.limits.first()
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
                limitStore.limits.collect { saved ->
                    limits = saved
                    // A limit may have been added, or its time lowered, for the open app.
                    foregroundPackage?.let(::watchLimit)
                    // Or one already warned about raised, switched off or deleted. With no limits
                    // left, there is no time worth reading.
                    val used = if (saved.isEmpty()) emptyMap() else readUsedToday(this@AppDetectorService)
                    updateLimitWarnings(UsedOn(LocalDate.now(), used))
                }
            } catch (e: IOException) {
                Log.w(TAG, "Stopped reading the daily limits", e)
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

        if (packageName != foregroundPackage) {
            foregroundPackage = packageName
            watchLimit(packageName)
        }
        blockIfNeeded(packageName)
    }

    /**
     * While [packageName] is on the screen and has a daily limit, reads the time used again just
     * before the limit would run out, and covers the app once it has. Replaces the watch of the
     * app that was on the screen before.
     */
    private fun watchLimit(packageName: String) {
        limitWatch?.cancel()
        limitWatch = scope.launch {
            while (true) {
                val today = LocalDate.now()
                // Reading the usage is only worth it for an app with a limit today. Checked again
                // later, because an app left open past midnight may have a limit on the new day.
                if (limitTimeLeftMs(packageName, limits, emptyMap(), today.dayOfWeek) == null) {
                    delay(LIMIT_CHECK_MS)
                    continue
                }
                val used = UsedOn(today, readUsedToday(this@AppDetectorService))
                usedToday = used
                updateLimitWarnings(used)
                val left = limitTimeLeftMs(packageName, limits, used.msByApp, today.dayOfWeek)
                    ?: continue
                if (left <= 0) blockIfNeeded(packageName)
                // Run out but still open, during a break: kept up to date, so the app is covered
                // when the break ends and the count resets at midnight.
                delay(nextLimitCheckMs(left, LIMIT_CHECK_MS))
            }
        }
    }

    /** Shows the blocked screen if [packageName] is blocked right now. */
    private fun blockIfNeeded(packageName: String) {
        val onBreak = isOnBreak(lastBreak, currentMoment(this))
        val resetDue = resetIsDue(resetRequest)
        val time = LocalDateTime.now()
        // A count from before midnight no longer applies.
        val used = usedToday?.takeIf { it.date == time.toLocalDate() }?.msByApp.orEmpty()
        val limited = limitedApps(limits, used, time.dayOfWeek)
        val reasons =
            blockReasons(packageName, nfcOn, nfcApps, periods, limited, time, onBreak, resetDue)
        if (reasons.isEmpty()) return
        val now = SystemClock.elapsedRealtime()
        if (!shouldShowBlockedScreen(packageName, lastShownPackage, lastShownAtMs, now)) return
        lastShownPackage = packageName
        lastShownAtMs = now
        val scheduleUntil =
            if (BlockReason.SCHEDULE in reasons) scheduleEnd(packageName, periods, time) else null
        // Used time starts again from zero at midnight.
        val limitUntil =
            if (BlockReason.LIMIT in reasons) time.toLocalDate().plusDays(1).atStartOfDay() else null
        val until = blockEnd(packageName, periods, limitUntil, time)
        startActivity(BlockedActivity.intent(this, reasons, scheduleUntil, limitUntil, until))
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

    /** Warns about the limits of the open app that are about to run out, after [used]. */
    private fun updateLimitWarnings(used: UsedOn) {
        // Without usage access nothing is counted, so no limit can run out.
        val counted = isUsageAccessAllowed(this)
        val day = used.date.dayOfWeek
        warnings.updateLimits(
            warnable = if (counted) warnableLimits(limits, used.msByApp, day) else emptyList(),
            toWarn = if (counted) {
                limitsToWarn(foregroundPackage, limits, used.msByApp, day)
            } else {
                emptyList()
            },
            usedMsByApp = used.msByApp,
            today = used.date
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
        warnings.clear()
        super.onDestroy()
    }
}
