package com.plewciozaur34.focustoad.blocking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.plewciozaur34.focustoad.settings.SettingsStore
import com.plewciozaur34.focustoad.ui.BlockedScreen
import com.plewciozaur34.focustoad.ui.rememberIsNight
import com.plewciozaur34.focustoad.ui.rememberNow
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.LocalDateTime

private const val EXTRA_REASON = "reason"
private const val EXTRA_UNTIL = "until"

/** Covers a blocked app. */
class BlockedActivity : ComponentActivity() {
    /** Goes up each time another app is blocked while this screen already exists. */
    private var timesReshown by mutableIntStateOf(0)

    /** Why the app is blocked. Changes if this screen is reused for another block. */
    private var reason by mutableStateOf(BlockReason.NFC)

    /** When the schedule stops blocking it, or null if that does not apply or never happens. */
    private var until by mutableStateOf<LocalDateTime?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        reason = reasonOf(intent)
        until = untilOf(intent)
        val settingsStore = SettingsStore(this)
        setContent {
            // null until the saved times have been read.
            val settings by settingsStore.settings.collectAsState(initial = null)
            // Going back would return to the blocked app, so it goes home instead.
            BackHandler { goHome() }
            // Waiting avoids showing a day screen for a moment at night.
            settings?.let { saved ->
                val isNight = rememberIsNight(saved)
                // The screen may be left open past the end of a period.
                val now = rememberNow()
                val current = reasonAt(reason, until, now)
                LaunchedEffect(current) { if (current == null) finish() }
                if (current == null) return@let
                FocusToadTheme(isNight = isNight) {
                    BlockedScreen(
                        reason = current,
                        until = until,
                        now = now,
                        timesReshown = timesReshown,
                        isNight = isNight,
                        onGoHome = ::goHome
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Keeps the newest intent, so recreating the screen (for example by rotating the
        // phone) still shows the latest reason.
        setIntent(intent)
        reason = reasonOf(intent)
        until = untilOf(intent)
        timesReshown++
    }

    /** An unknown or missing reason falls back to NFC instead of crashing. */
    private fun reasonOf(intent: Intent): BlockReason =
        BlockReason.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_REASON) }
            ?: BlockReason.NFC

    private fun untilOf(intent: Intent): LocalDateTime? =
        intent.getStringExtra(EXTRA_UNTIL)?.let(LocalDateTime::parse)

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    companion object {
        /** Opens the blocked screen from outside an Activity, which needs a new "task". */
        fun intent(context: Context, reason: BlockReason, until: LocalDateTime?): Intent =
            Intent(context, BlockedActivity::class.java)
                .putExtra(EXTRA_REASON, reason.name)
                .putExtra(EXTRA_UNTIL, until?.toString())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
