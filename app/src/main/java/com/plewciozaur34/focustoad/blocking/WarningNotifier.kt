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
import com.plewciozaur34.focustoad.ui.formatTime
import java.text.Collator
import java.time.Duration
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

    private fun show(block: UpcomingBlock) {
        // Uninstalled apps have no name, and need no warning.
        val names = block.apps.mapNotNull(::appName).sortedWith(Collator.getInstance())
        if (names.isEmpty()) {
            manager.cancel(idFor(block.start))
            return
        }
        // High importance makes it pop up over the app you are using. Creating it again is harmless.
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.warning_channel),
                NotificationManager.IMPORTANCE_HIGH
            )
        )
        val text = context.getString(R.string.warning_text, names.joinToString())
        val open = PendingIntent.getActivity(
            context,
            0,
            // Or a second copy of FocusToad would open on top of one already in the background.
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )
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
            .setContentIntent(open)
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
}
