package com.plewciozaur34.focustoad.limit

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How far before midnight events are read, so an app already open at midnight is counted. */
private const val LOOK_BACK_MS = 24 * 60 * 60_000L

/**
 * How long each app has been in front today, since midnight, in milliseconds. Empty without usage
 * access.
 */
suspend fun readUsedToday(context: Context): Map<String, Long> = withContext(Dispatchers.IO) {
    val nowMs = System.currentTimeMillis()
    val midnightMs = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val manager = context.getSystemService(UsageStatsManager::class.java)
    // Usage access can be taken away between the check and this read.
    val raw = try {
        manager.queryEvents(midnightMs - LOOK_BACK_MS, nowMs)
    } catch (_: SecurityException) {
        null
    } ?: return@withContext emptyMap()
    val events = mutableListOf<UsageEvent>()
    val event = UsageEvents.Event()
    while (raw.getNextEvent(event)) {
        val kind = when (event.eventType) {
            UsageEvents.Event.ACTIVITY_RESUMED -> UsageEventKind.Resumed
            UsageEvents.Event.ACTIVITY_PAUSED -> UsageEventKind.Paused
            UsageEvents.Event.SCREEN_NON_INTERACTIVE -> UsageEventKind.ScreenOff
            UsageEvents.Event.DEVICE_SHUTDOWN -> UsageEventKind.Shutdown
            else -> null
        } ?: continue
        events += UsageEvent(
            timeMs = event.timeStamp,
            kind = kind,
            packageName = event.packageName.orEmpty(),
            screen = event.className.orEmpty()
        )
    }
    foregroundMillis(events, midnightMs, nowMs)
}
