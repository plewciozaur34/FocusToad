package com.plewciozaur34.focustoad

import android.Manifest
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.nfc.tech.NfcA
import android.nfc.tech.NfcB
import android.nfc.tech.NfcF
import android.nfc.tech.NfcV
import android.nfc.tech.TagTechnology
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.blocking.BreakStore
import com.plewciozaur34.focustoad.blocking.EmergencyBreak
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.blocking.isBlockActive
import com.plewciozaur34.focustoad.blocking.isLimitReached
import com.plewciozaur34.focustoad.nfc.NfcAvailability
import com.plewciozaur34.focustoad.nfc.RegisterResult
import com.plewciozaur34.focustoad.nfc.TagUiState
import com.plewciozaur34.focustoad.nfc.registerTag
import com.plewciozaur34.focustoad.permissions.PermissionStep
import com.plewciozaur34.focustoad.permissions.WalkthroughStore
import com.plewciozaur34.focustoad.permissions.areNotificationsOn
import com.plewciozaur34.focustoad.permissions.isAccessibilityOn
import com.plewciozaur34.focustoad.permissions.isUsageAccessAllowed
import com.plewciozaur34.focustoad.permissions.missingSteps
import com.plewciozaur34.focustoad.permissions.settingsIntent
import com.plewciozaur34.focustoad.limit.LimitStore
import com.plewciozaur34.focustoad.limit.readUsedToday
import com.plewciozaur34.focustoad.schedule.ScheduleStore
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.settings.SettingsStore
import com.plewciozaur34.focustoad.ui.MainScreen
import com.plewciozaur34.focustoad.ui.PermissionWalkthrough
import com.plewciozaur34.focustoad.ui.rememberIsNight
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicBoolean

private const val HOLD_LIMIT_MS = 15_000L
private const val POLL_MS = 200L
private const val RESET_CHECK_MS = 1000L
private const val FALLBACK_WAIT_MS = 3_000L
// A refusal faster than this means Android showed no dialog.
private const val NO_DIALOG_MS = 500L

/** The saved break, wrapped so that "not read yet" differs from "never taken". */
private data class SavedBreak(val last: EmergencyBreak?)

class MainActivity : ComponentActivity() {
    private lateinit var nfcAppsStore: NfcAppsStore

    // null on a phone without NFC.
    private var nfcAdapter: NfcAdapter? = null

    // Not saved on rotation: scanning stops whenever the app leaves the screen.
    private var availability by mutableStateOf(NfcAvailability.Missing)
    private var scanning by mutableStateOf(false)
    private var registerResult by mutableStateOf<RegisterResult?>(null)

    // What is not allowed or switched on yet.
    private var missing by mutableStateOf(emptyList<PermissionStep>())

    // When the notification permission was last asked for.
    private var askedAtMs = 0L

    private val askForNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // After being refused for good, Android no longer asks, so only the settings are left.
            // Closing the dialog without choosing looks the same, except that it takes longer.
            val noDialog = SystemClock.elapsedRealtime() - askedAtMs < NO_DIALOG_MS
            if (!granted && noDialog &&
                !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
            ) {
                startActivity(settingsIntent(this, PermissionStep.Notifications))
            }
        }

    // Numbers each scan, so a late result from a cancelled scan can be told apart and ignored.
    private var scanId = 0

    // True once a tag has been taken in the current scan.
    private val writing = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        nfcAppsStore = NfcAppsStore(this)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        val walkthroughStore = WalkthroughStore(this)
        val settingsStore = SettingsStore(this)
        val breakStore = BreakStore(this)
        val scheduleStore = ScheduleStore(this)
        val limitStore = LimitStore(this)
        val savedBreaks = breakStore.lastBreak.map(::SavedBreak)
        // Read at the moment of saving, so a block that has just started counts.
        val blockActive = combine(
            nfcAppsStore.isOn, scheduleStore.periods, limitStore.limits
        ) { nfcOn, periods, limits ->
            val now = LocalDateTime.now()
            val used = readUsedToday(this)
            val limitReached = limits.any { isLimitReached(it, used, now.dayOfWeek) }
            isBlockActive(nfcOn, periods, now, limitReached)
        }
        refreshPermissions()
        // Also here, so a due reset shows at once, even with the accessibility service off.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    nfcAppsStore.applyDueReset()
                    delay(RESET_CHECK_MS)
                }
            }
        }
        setContent {
            // null until the saved choice has been read.
            val nfcApps by nfcAppsStore.apps.collectAsState(initial = null)
            val nfcOn by nfcAppsStore.isOn.collectAsState(initial = false)
            val tag by nfcAppsStore.tag.collectAsState(initial = null)
            val resetRequest by nfcAppsStore.resetRequest.collectAsState(initial = null as ResetRequest?)
            val savedBreak by savedBreaks.collectAsState(initial = null)
            val periods by scheduleStore.periods.collectAsState(initial = null)
            val limits by limitStore.limits.collectAsState(initial = null)
            val walkthroughDone by walkthroughStore.isDone.collectAsState(initial = null)
            val settings by settingsStore.settings.collectAsState(initial = null)
            // The steps the walkthrough is showing. Empty while it is closed.
            var steps by rememberSaveable { mutableStateOf(emptyList<PermissionStep>()) }
            // Opens the walkthrough by itself the first time.
            LaunchedEffect(walkthroughDone) {
                if (walkthroughDone == false && steps.isEmpty()) {
                    if (missing.isEmpty()) walkthroughStore.setDone() else steps = missing
                }
            }
            // The default times are only used for the moment before the saved ones are read.
            FocusToadTheme(isNight = rememberIsNight(settings ?: Settings())) {
                // Waiting avoids showing, and then saving over, an empty choice.
                val apps = nfcApps
                val done = walkthroughDone
                val saved = settings
                val breaks = savedBreak
                val schedule = periods
                val dailyLimits = limits
                if (steps.isNotEmpty()) {
                    PermissionWalkthrough(
                        steps = steps,
                        missing = missing,
                        canClose = done == true,
                        onAllow = ::allow,
                        onFinish = {
                            steps = emptyList()
                            lifecycleScope.launch { walkthroughStore.setDone() }
                        }
                    )
                } else if (apps != null && saved != null && breaks != null && done != null &&
                    schedule != null && dailyLimits != null &&
                    (done || missing.isEmpty())
                ) {
                    MainScreen(
                        nfcApps = apps,
                        onNfcAppChange = { packageName, blocked ->
                            lifecycleScope.launch { nfcAppsStore.setBlocked(packageName, blocked) }
                        },
                        nfcOn = nfcOn,
                        onNfcOnChange = { on -> lifecycleScope.launch { nfcAppsStore.setOn(on) } },
                        tag = TagUiState(
                            registered = tag != null,
                            availability = availability,
                            scanning = scanning,
                            result = registerResult
                        ),
                        onRegisterTag = ::startScanning,
                        onCancelRegisterTag = ::stopScanning,
                        lastBreak = breaks.last,
                        onStartBreak = {
                            lifecycleScope.launch {
                                breakStore.start(saved.breakMinutes, blockActive)
                            }
                        },
                        onEndBreak = { lifecycleScope.launch { breakStore.end() } },
                        resetRequest = resetRequest,
                        onRequestReset = { lifecycleScope.launch { nfcAppsStore.requestReset() } },
                        onCancelReset = { lifecycleScope.launch { nfcAppsStore.cancelReset() } },
                        settings = saved,
                        onNightStartChange = { minutes ->
                            lifecycleScope.launch { settingsStore.setNightStart(minutes) }
                        },
                        onNightEndChange = { minutes ->
                            lifecycleScope.launch { settingsStore.setNightEnd(minutes) }
                        },
                        onBreakMinutesChange = { minutes ->
                            lifecycleScope.launch {
                                settingsStore.setBreakMinutes(minutes, blockActive)
                            }
                        },
                        onOpenSettings = ::stopScanning,
                        missing = missing,
                        onSetUp = { step ->
                            // Or a tag could be registered with the NFC tab out of sight.
                            stopScanning()
                            steps = listOf(step)
                        },
                        periods = schedule,
                        onSavePeriod = { period ->
                            lifecycleScope.launch { scheduleStore.save(period) }
                        },
                        onDeletePeriod = { id ->
                            lifecycleScope.launch { scheduleStore.delete(id) }
                        },
                        onPeriodEnabledChange = { id, enabled ->
                            lifecycleScope.launch { scheduleStore.setEnabled(id, enabled) }
                        },
                        limits = dailyLimits,
                        onSaveLimit = { limit -> lifecycleScope.launch { limitStore.save(limit) } },
                        onDeleteLimit = { id -> lifecycleScope.launch { limitStore.delete(id) } },
                        onLimitEnabledChange = { id, enabled ->
                            lifecycleScope.launch { limitStore.setEnabled(id, enabled) }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Also here, because NFC can be switched from the quick settings without leaving the app.
        if (hasFocus) refreshPermissions()
    }

    /** Checked again each time, because all of these can be changed in the phone's settings. */
    private fun refreshPermissions() {
        availability = when {
            nfcAdapter == null -> NfcAvailability.Missing
            nfcAdapter?.isEnabled == false -> NfcAvailability.Off
            else -> NfcAvailability.Available
        }
        missing = missingSteps(
            accessibilityOn = isAccessibilityOn(this),
            usageAccessAllowed = isUsageAccessAllowed(this),
            notificationsOn = areNotificationsOn(this),
            nfc = availability
        )
    }

    /** Asks for [step], or opens the page of the phone's settings where it is allowed. */
    private fun allow(step: PermissionStep) {
        val canAsk = step == PermissionStep.Notifications &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (canAsk) {
            askedAtMs = SystemClock.elapsedRealtime()
            askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startActivity(settingsIntent(this, step))
        }
    }

    override fun onPause() {
        stopScanning()
        // An old result would be out of date when the app comes back.
        registerResult = null
        super.onPause()
    }

    /** Waits for a tag to be held to the phone. Reader mode only works while the app is in front. */
    private fun startScanning() {
        val adapter = nfcAdapter ?: return
        if (!adapter.isEnabled) return
        registerResult = null
        scanning = true
        val thisScan = ++scanId
        writing.set(false)
        adapter.enableReaderMode(
            this,
            { tag ->
                // Only one tag per scan, even if the tag is held on or another one is tapped
                // before the result is shown.
                if (writing.compareAndSet(false, true)) {
                    // Called on a background thread of its own, so waiting here is fine.
                    val result = runBlocking { registerTag(tag, nfcAppsStore) }
                    var finished = false
                    runOnUiThread {
                        // Ignored if the scan was cancelled or replaced in the meantime.
                        if (scanning && thisScan == scanId) {
                            registerResult = result
                            // Reader mode stays on, so the tag still held to the phone is not
                            // taken as a tap that switches blocking.
                            scanning = false
                            scanId++
                            finished = true
                        }
                    }
                    waitUntilRemoved(tag)
                    runOnUiThread {
                        // Not if another scan has started, which needs reader mode.
                        if (finished && !scanning && thisScan + 1 == scanId) {
                            nfcAdapter?.disableReaderMode(this)
                        }
                    }
                }
            },
            // Android must check for NDEF, or the tag does not list it and cannot be written to.
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V,
            null
        )
    }

    /** Blocks until the tag is moved away from the phone, or a while has passed. */
    private fun waitUntilRemoved(tag: Tag) {
        // A tag that was blank before registering has no Ndef, so any technology it lists will do.
        val tech: TagTechnology = listOfNotNull(
            Ndef.get(tag),
            NdefFormatable.get(tag),
            NfcA.get(tag),
            NfcB.get(tag),
            NfcF.get(tag),
            NfcV.get(tag)
        ).firstOrNull() ?: run {
            // Nothing to ask, so wait a short while instead.
            Thread.sleep(FALLBACK_WAIT_MS)
            return
        }
        try {
            tech.connect()
            val giveUpAt = SystemClock.elapsedRealtime() + HOLD_LIMIT_MS
            while (tech.isConnected && SystemClock.elapsedRealtime() < giveUpAt) {
                Thread.sleep(POLL_MS)
            }
        } catch (_: Exception) {
            // Could not connect, or the tag is already gone.
        } finally {
            try {
                tech.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun stopScanning() {
        if (!scanning) return
        scanning = false
        scanId++
        nfcAdapter?.disableReaderMode(this)
    }
}
