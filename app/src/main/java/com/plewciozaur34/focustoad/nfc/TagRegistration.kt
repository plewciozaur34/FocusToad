package com.plewciozaur34.focustoad.nfc

import android.nfc.FormatException
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException

/** The kind of record the code is written as. Reading the tag later looks for the same one. */
internal const val RECORD_DOMAIN = "com.plewciozaur34.focustoad"
internal const val RECORD_TYPE = "tag"

/**
 * Makes [tag] the FocusToad tag: writes a new random code onto it, then saves the code and the
 * tag's serial number on the phone. The tag is written first, so that if writing fails the
 * previous tag keeps working.
 */
suspend fun registerTag(tag: Tag, store: NfcAppsStore): RegisterResult = try {
    registerTagUnchecked(tag, store)
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    // Saving or the NFC chip failed. Reported as a failure, rather than crashing the app.
    RegisterResult.Failed
}

private suspend fun registerTagUnchecked(tag: Tag, store: NfcAppsStore): RegisterResult {
    // Checked here, when the tag is tapped, and not only when the button was pressed.
    if (!canRegisterTag(hasTag = store.tag.first() != null, nfcOn = store.isOn.first())) {
        return RegisterResult.BlockedWhileOn
    }

    val secret = newSecret()
    val written = withContext(Dispatchers.IO) { writeSecret(tag, secret) }
    if (written != RegisterResult.Success) return written

    store.setTag(RegisteredTag(secret = secret, uid = tag.id.toHex()))
    return RegisterResult.Success
}

/** Writes [secret] onto the tag, replacing whatever it held. Blocks until done. */
private fun writeSecret(tag: Tag, secret: String): RegisterResult {
    val message = NdefMessage(
        NdefRecord.createExternal(RECORD_DOMAIN, RECORD_TYPE, secret.toByteArray(Charsets.US_ASCII))
    )
    return try {
        val ndef = Ndef.get(tag)
        if (ndef != null) {
            ndef.use {
                it.connect()
                when {
                    !it.isWritable -> RegisterResult.NotWritable
                    message.toByteArray().size > it.maxSize -> RegisterResult.TooSmall
                    else -> {
                        it.writeNdefMessage(message)
                        RegisterResult.Success
                    }
                }
            }
        } else {
            // A blank tag has no format yet; formatting it writes the message at the same time.
            val formatable = NdefFormatable.get(tag) ?: return RegisterResult.Unsupported
            formatable.use {
                it.connect()
                it.format(message)
                RegisterResult.Success
            }
        }
    } catch (_: IOException) {
        RegisterResult.Failed
    } catch (_: FormatException) {
        RegisterResult.Failed
    }
}
