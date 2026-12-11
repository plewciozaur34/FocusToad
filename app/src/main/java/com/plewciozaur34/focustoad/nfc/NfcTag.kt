package com.plewciozaur34.focustoad.nfc

import java.security.SecureRandom

/**
 * The tag FocusToad was set up with. [secret] is the random code written onto the tag, and
 * [uid] is the tag's own serial number. Both are saved as text.
 */
data class RegisteredTag(val secret: String, val uid: String)

/** Whether the phone can read tags right now. */
enum class NfcAvailability { Available, Off, Missing }

/** How registering a tag ended. */
enum class RegisterResult {
    Success,

    /** Blocking is on, so the tag cannot be replaced. */
    BlockedWhileOn,

    /** The tag is locked, or cannot hold data. */
    NotWritable,

    /** The code does not fit on the tag. */
    TooSmall,

    /** The tag is not a type FocusToad can write to. */
    Unsupported,

    /** The tag was moved away, or writing failed for another reason. */
    Failed
}

/** What the NFC tab needs to know about the tag. */
data class TagUiState(
    val registered: Boolean = false,
    val availability: NfcAvailability = NfcAvailability.Available,
    val scanning: Boolean = false,
    val result: RegisterResult? = null
)

/**
 * The first tag can be registered at any time. A tag that is already registered ([hasTag]) can only be
 * replaced while NFC blocking is off, so a block cannot be escaped by registering another tag.
 */
fun canRegisterTag(hasTag: Boolean, nfcOn: Boolean): Boolean = !hasTag || !nfcOn

/** Whether a scanned tag is the registered one: same code on the tag, and same serial number. */
fun isRegisteredTag(registered: RegisteredTag?, secret: String?, uid: String): Boolean =
    registered != null && secret == registered.secret && uid == registered.uid

/** What tapping a tag does. */
enum class TapOutcome { TurnedOn, TurnedOff, NotYourTag }

/** Tapping the registered tag switches NFC blocking; any other tag does nothing. */
fun tapOutcome(registered: RegisteredTag?, secret: String?, uid: String, nfcOn: Boolean): TapOutcome =
    when {
        !isRegisteredTag(registered, secret, uid) -> TapOutcome.NotYourTag
        nfcOn -> TapOutcome.TurnedOff
        else -> TapOutcome.TurnedOn
    }

/** A new random code, as 32 hex characters. */
fun newSecret(random: SecureRandom = SecureRandom()): String =
    ByteArray(SECRET_BYTES).also(random::nextBytes).toHex()

fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

private const val SECRET_BYTES = 16
