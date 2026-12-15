package com.plewciozaur34.focustoad.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.plewciozaur34.focustoad.MainActivity
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.limit.DailyLimit
import com.plewciozaur34.focustoad.ui.formatTime
import java.text.Collator
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

private const val CHANNEL_ID = "warnings"

/**
 * Shows the warning notifications, and takes them away again once their block has started or is no
 * longer coming.
 */
class WarningNotifier(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    // What has been warned about, so each warning only sounds once.
    private val shown = mutableMapOf<LocalDateTime, Set<String>>()

    // The limits warned about, and on which day, so each limit warns once a day.
    private val warnedLimits = mutableMapOf<Int, LocalDate>()

    /** Brings the notifications in line with [blocks], everything to warn about right now. */
    fun update(blocks: List<UpcomingBlock>) {
        val gone = shown.keys - blocks.map { it.start }.toSet()
        gone.forEach {
            manager.cancel(idFor(it))
            shown.remove(it)
        }
        // Android drops these silently. Not remembering them means they still show if
        // notifications are switched on before the start.
        if (!manager.areNotificationsEnabled()) return
        blocks.forEach {
            if (shown[it.start] != it.apps) {
                show(it)
                shown[it.start] = it.apps
            }
        }
    }

    /**
     * Brings the daily-limit warnings in line: shows one for each limit in [toWarn] not yet warned
     * about [today], and takes away those that are no longer in [warnable] (see [warnableLimits]),
     * because the limit has run out, was raised, switched off or deleted.
     */
    fun updateLimits(
        warnable: List<DailyLimit>,
        toWarn: List<DailyLimit>,
        usedMsByApp: Map<String, Long>,
        today: LocalDate
    ) {
        val keep = warnable.map { it.id }.toSet()
        warnedLimits.filter { (id, day) -> id !in keep || day != today }.keys.forEach {
            manager.cancel(limitNotificationId(it))
            warnedLimits.remove(it)
        }
        // A warning shown before the service restarted is not in warnedLimits, but must still go
        // once it no longer applies.
        manager.activeNotifications
            .filter { it.id < 0 && limitIdOf(it.id) !in keep }
            .forEach { manager.cancel(it.id) }
        // As above: dropped silently, so not remembered.
        if (!manager.areNotificationsEnabled()) return
        toWarn.filter { it.id !in warnedLimits }.forEach {
            showLimit(it, limitLeftMs(it, usedMsByApp), today)
            warnedLimits[it.id] = today
        }
    }

    /** Takes every warning away. */
    fun clear() {
        update(emptyList())
        warnedLimits.keys.forEach { manager.cancel(limitNotificationId(it)) }
        warnedLimits.clear()
    }

    private fun showLimit(limit: DailyLimit, leftMs: Long, today: LocalDate) {
        val names = limit.apps.mapNotNull(::appName).sortedWith(Collator.getInstance())
        if (names.isEmpty()) return
        createChannel()
        val appsText = names.joinToString()
        // A limit without a name is known by its apps, as on the Daily limit tab.
        val title = context.getString(
            R.string.limit_warning_title,
            limit.name.ifEmpty { appsText },
            warningMinutes(leftMs)
        )
        val text = context.getString(R.string.limit_warning_text, appsText)
        val untilMidnight =
            Duration.between(LocalDateTime.now(), today.plusDays(1).atStartOfDay()).toMillis()
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tab_limit)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openApp())
            .setAutoCancel(true)
            // The used time starts over at midnight.
            .setTimeoutAfter(untilMidnight.coerceAtLeast(1))
            .build()
        manager.notify(limitNotificationId(limit.id), notification)
    }

    // High importance makes it pop up over the app you are using. Creating it again is harmless.
    private fun createChannel() {
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.warning_channel),
                NotificationManager.IMPORTANCE_HIGH
            )
        )
    }

    private fun openApp(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        // Or a second copy of FocusToad would open on top of one already in the background.
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE
    )

    private fun show(block: UpcomingBlock) {
        // Uninstalled apps have no name, and need no warning.
        val names = block.apps.mapNotNull(::appName).sortedWith(Collator.getInstance())
        if (names.isEmpty()) {
            manager.cancel(idFor(block.start))
            return
        }
        createChannel()
        val text = context.getString(R.string.warning_text, names.joinToString())
        val left = Duration.between(LocalDateTime.now(), block.start).toMillis()
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tab_schedule)
            .setContentTitle(
                context.getString(
                    R.string.warning_title,
                    formatTime(context, block.start.toLocalTime())
                )
            )
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openApp())
            .setAutoCancel(true)
            // A change to the list of apps is shown quietly.
            .setOnlyAlertOnce(true)
            // Also goes away on time if the phone is asleep when the block starts.
            .setTimeoutAfter(left.coerceAtLeast(1))
            .build()
        manager.notify(idFor(block.start), notification)
    }

    private fun appName(packageName: String): String? =
        try {
            val manager = context.packageManager
            manager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
                .loadLabel(manager)
                .toString()
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }

    /** One notification for each start time. */
    private fun idFor(start: LocalDateTime): Int =
        (start.toEpochSecond(ZoneOffset.UTC) / 60).toInt()

    /** One for each limit. Below zero, so it never clashes with a start time. */
    private fun limitNotificationId(limitId: Int): Int = -limitId

    private fun limitIdOf(notificationId: Int): Int = -notificationId
}
