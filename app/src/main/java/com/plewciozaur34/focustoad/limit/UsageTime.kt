package com.plewciozaur34.focustoad.limit

/** The kinds of the phone's usage events that matter for counting time. */
enum class UsageEventKind {
    /** One of the app's screens came to the front. */
    Resumed,

    /** One of the app's screens left the front. */
    Paused,

    /** The screen went off. Every app stops counting. */
    ScreenOff,

    /** The phone was switched off. Every app stops counting. */
    Shutdown
}

/**
 * One usage event, read from the phone. [screen] tells an app's screens apart, because one can come
 * to the front before the one it replaces has left. Both are empty for screen-off and shutdown.
 */
data class UsageEvent(
    val timeMs: Long,
    val kind: UsageEventKind,
    val packageName: String = "",
    val screen: String = ""
)

/**
 * How long each app was in front between [fromMs] and [toMs], in milliseconds. An app counts from
 * when its first screen comes to the front until its last one leaves, the screen goes off or the
 * phone is switched off. An app still in front at [toMs] counts until then.
 *
 * [events] should start before [fromMs], so an app already in front at [fromMs] is counted. Events
 * after [toMs] are ignored.
 */
fun foregroundMillis(events: List<UsageEvent>, fromMs: Long, toMs: Long): Map<String, Long> {
    val totals = mutableMapOf<String, Long>()
    // For each app in front: its screens in front, and when it came to the front.
    val openScreens = mutableMapOf<String, MutableSet<String>>()
    val since = mutableMapOf<String, Long>()

    fun close(packageName: String, atMs: Long) {
        val start = since.remove(packageName) ?: return
        openScreens.remove(packageName)
        val counted = minOf(atMs, toMs) - maxOf(start, fromMs)
        if (counted > 0) totals[packageName] = (totals[packageName] ?: 0L) + counted
    }

    for (event in events.filter { it.timeMs <= toMs }.sortedBy { it.timeMs }) {
        when (event.kind) {
            UsageEventKind.Resumed -> {
                val screens = openScreens.getOrPut(event.packageName) { mutableSetOf() }
                if (screens.isEmpty()) since[event.packageName] = event.timeMs
                screens += event.screen
            }
            UsageEventKind.Paused -> {
                // A screen that came to the front before the events start can't be counted.
                val screens = openScreens[event.packageName] ?: continue
                screens -= event.screen
                if (screens.isEmpty()) close(event.packageName, event.timeMs)
            }
            UsageEventKind.ScreenOff, UsageEventKind.Shutdown ->
                since.keys.toList().forEach { close(it, event.timeMs) }
        }
    }
    since.keys.toList().forEach { close(it, toMs) }
    return totals
}
