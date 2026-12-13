package com.plewciozaur34.focustoad.blocking

/** Which rule is blocking an app. Schedules and daily limits will be added here. */
enum class BlockReason { NFC }

/**
 * The one place that decides whether an app is blocked. Returns why [packageName] is blocked
 * right now, or null if it can be used. During an emergency break ([onBreak]) nothing is blocked.
 * A lost-tag reset that is due ([resetDue]) lifts NFC blocking, even before it has been saved.
 */
fun blockReason(
    packageName: String,
    nfcOn: Boolean,
    nfcApps: Set<String>,
    onBreak: Boolean,
    resetDue: Boolean
): BlockReason? =
    if (!onBreak && nfcOn && !resetDue && packageName in nfcApps) BlockReason.NFC else null

/**
 * Whether an app may be ticked ([blocked] is true) or unticked on the NFC list. While NFC blocking
 * is on, the list can only be made stricter: apps can be added, but not removed.
 */
fun canChangeNfcApp(blocked: Boolean, nfcOn: Boolean): Boolean = blocked || !nfcOn

/** The emergency break length cannot be changed while a block is active. */
fun canChangeBreakLength(nfcOn: Boolean): Boolean = !nfcOn

/** Events closer together than this, for the same app, count as one block. */
const val REPEAT_WINDOW_MS = 1000L

/**
 * Whether to open the blocked screen. A blocked app that opens several windows in a row would
 * otherwise bring the screen up again and again, and change its message while you read it.
 */
fun shouldShowBlockedScreen(
    packageName: String,
    lastShownPackage: String?,
    lastShownAtMs: Long,
    nowMs: Long
): Boolean = packageName != lastShownPackage || nowMs - lastShownAtMs >= REPEAT_WINDOW_MS
