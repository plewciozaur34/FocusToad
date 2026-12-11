package com.plewciozaur34.focustoad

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.nfc.NfcAvailability
import com.plewciozaur34.focustoad.nfc.RegisterResult
import com.plewciozaur34.focustoad.nfc.TagUiState
import com.plewciozaur34.focustoad.nfc.registerTag
import com.plewciozaur34.focustoad.ui.MainScreen
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean

private const val HOLD_LIMIT_MS = 15_000L
private const val POLL_MS = 200L
private const val FALLBACK_WAIT_MS = 3_000L

class MainActivity : ComponentActivity() {
    private lateinit var nfcAppsStore: NfcAppsStore

    // null on a phone without NFC.
    private var nfcAdapter: NfcAdapter? = null

    // Not saved on rotation: scanning stops whenever the app leaves the screen.
    private var availability by mutableStateOf(NfcAvailability.Missing)
    private var scanning by mutableStateOf(false)
    private var registerResult by mutableStateOf<RegisterResult?>(null)

    // Numbers each scan, so a late result from a cancelled scan can be told apart and ignored.
    private var scanId = 0

    // True once a tag has been taken in the current scan.
    private val writing = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        nfcAppsStore = NfcAppsStore(this)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        setContent {
            // null until the saved choice has been read.
            val nfcApps by nfcAppsStore.apps.collectAsState(initial = null)
            val nfcOn by nfcAppsStore.isOn.collectAsState(initial = false)
            val tag by nfcAppsStore.tag.collectAsState(initial = null)
            // Temporary switch, until day and night follow the times in settings.
            var isNight by rememberSaveable { mutableStateOf(false) }
            FocusToadTheme(isNight = isNight) {
                // Waiting avoids showing, and then saving over, an empty choice.
                nfcApps?.let { apps ->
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
                        isNight = isNight,
                        onToggleNight = { isNight = !isNight }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Checked again here, because NFC may have been switched on in the phone's settings.
        availability = when {
            nfcAdapter == null -> NfcAvailability.Missing
            nfcAdapter?.isEnabled == false -> NfcAvailability.Off
            else -> NfcAvailability.Available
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
