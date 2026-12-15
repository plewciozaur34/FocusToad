package com.plewciozaur34.focustoad.blocking

import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import java.time.LocalDateTime

/** A rule that can block an app. */
enum class BlockReason { NFC, SCHEDULE, LIMIT }

/**
 * The one place that decides whether an app is blocked. Returns every rule that blocks
 * [packageName] right now; empty if it can be used. [limitedApps] are the apps whose daily limit has
 * run out today. During an emergency break ([onBreak]) nothing is blocked. A lost-tag reset that is
 * due ([resetDue]) lifts NFC blocking, even before it has been saved.
 */
fun blockReasons(
    packageName: String,
    nfcOn: Boolean,
    nfcApps: Set<String>,
    periods: List<SchedulePeriod>,
    limitedApps: Set<String>,
    now: LocalDateTime,
    onBreak: Boolean,
    resetDue: Boolean
): Set<BlockReason> {
    if (onBreak) return emptySet()
    return buildSet {
        if (nfcOn && !resetDue && packageName in nfcApps) add(BlockReason.NFC)
        if (packageName in scheduledApps(periods, now)) add(BlockReason.SCHEDULE)
        if (packageName in limitedApps) add(BlockReason.LIMIT)
    }
}

/**
 * Whether an app may be ticked ([blocked] is true) or unticked on the NFC list. While NFC blocking
 * is on, the list can only be made stricter: apps can be added, but not removed.
 */
fun canChangeNfcApp(blocked: Boolean, nfcOn: Boolean): Boolean = blocked || !nfcOn

/**
 * Whether an app's box in an app list can be tapped. Apps in [lockedApps] are being blocked, so
 * they can be ticked but not unticked.
 */
fun canToggleApp(packageName: String, checked: Boolean, lockedApps: Set<String>): Boolean =
    !checked || packageName !in lockedApps

/** The emergency break length cannot be changed while a block is active. */
fun canChangeBreakLength(blockActive: Boolean): Boolean = !blockActive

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
