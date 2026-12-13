package com.plewciozaur34.focustoad.nfc

import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.lifecycle.lifecycleScope
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Opened by Android when a tag with a FocusToad code is held to the phone, even when the app is
 * closed. It has no screen: it switches NFC blocking if the tag is the registered one, shows a
 * short message and closes.
 */
class TagTapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tag = intent?.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
        if (tag == null) {
            finish()
            return
        }
        val appContext = applicationContext
        // Not cancelled if the activity closes early, so the switch and the message are never lost.
        lifecycleScope.launch(NonCancellable) {
            val message = try {
                handleTap(tag)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Reading the tag or saving failed. Nothing was switched.
                R.string.tap_failed
            }
            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    @StringRes
    private suspend fun handleTap(tag: Tag): Int {
        val store = NfcAppsStore(this)
        // So that a tap after the 24 hours finds blocking already off, and turns it on.
        store.applyDueReset()
        val outcome = tapOutcome(
            registered = store.tag.first(),
            secret = readSecret(tag),
            uid = tag.id.toHex(),
            nfcOn = store.isOn.first()
        )
        return when (outcome) {
            TapOutcome.TurnedOn -> {
                store.setOn(true)
                R.string.tap_turned_on
            }
            TapOutcome.TurnedOff -> {
                store.setOn(false)
                R.string.tap_turned_off
            }
            TapOutcome.NotYourTag -> R.string.tap_not_your_tag
        }
    }

    /** The code on the tag, or null if the tag has no FocusToad record. Uses what Android already read. */
    private fun readSecret(tag: Tag): String? {
        val message = Ndef.get(tag)?.cachedNdefMessage ?: return null
        val record = message.records.firstOrNull {
            it.tnf == NdefRecord.TNF_EXTERNAL_TYPE &&
                it.type.toString(Charsets.US_ASCII) == "$RECORD_DOMAIN:$RECORD_TYPE"
        } ?: return null
        return record.payload.toString(Charsets.US_ASCII)
    }
}
