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

private const val EXTRA_REASONS = "reasons"
private const val EXTRA_SCHEDULE_UNTIL = "schedule_until"
private const val EXTRA_LIMIT_UNTIL = "limit_until"
private const val EXTRA_UNTIL = "until"

/** Covers a blocked app. */
class BlockedActivity : ComponentActivity() {
    /** Goes up each time another app is blocked while this screen already exists. */
    private var timesReshown by mutableIntStateOf(0)

    /** The rules that block the app. Changes if this screen is reused for another block. */
    private var reasons by mutableStateOf(setOf(BlockReason.NFC))

    /** When the periods stop blocking it, or null if they never do. */
    private var scheduleUntil by mutableStateOf<LocalDateTime?>(null)

    /** When its daily limit starts over. */
    private var limitUntil by mutableStateOf<LocalDateTime?>(null)

    /**
     * When the periods and limits together stop blocking it, or null if that never happens. The
     * NFC tag is left aside.
     */
    private var until by mutableStateOf<LocalDateTime?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readExtras(intent)
        val settingsStore = SettingsStore(this)
        setContent {
            // null until the saved times have been read.
            val settings by settingsStore.settings.collectAsState(initial = null)
            // Going back would return to the blocked app, so it goes home instead.
            BackHandler { goHome() }
            // Waiting avoids showing a day screen for a moment at night.
            settings?.let { saved ->
                val isNight = rememberIsNight(saved)
                // The screen may be left open past the end of a period, or past midnight.
                val now = rememberNow()
                val current = reasonsAt(reasons, scheduleUntil, limitUntil, now)
                LaunchedEffect(current) { if (current.isEmpty()) finish() }
                if (current.isEmpty()) return@let
                FocusToadTheme(isNight = isNight) {
                    BlockedScreen(
                        reasons = current,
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
        readExtras(intent)
        timesReshown++
    }

    private fun readExtras(intent: Intent) {
        reasons = reasonsOf(intent)
        scheduleUntil = timeOf(intent, EXTRA_SCHEDULE_UNTIL)
        limitUntil = timeOf(intent, EXTRA_LIMIT_UNTIL)
        until = timeOf(intent, EXTRA_UNTIL)
    }

    /** Unknown or missing reasons fall back to NFC instead of crashing. */
    private fun reasonsOf(intent: Intent): Set<BlockReason> {
        val names = intent.getStringArrayExtra(EXTRA_REASONS).orEmpty()
        return BlockReason.entries.filter { it.name in names }.toSet()
            .ifEmpty { setOf(BlockReason.NFC) }
    }

    private fun timeOf(intent: Intent, name: String): LocalDateTime? =
        intent.getStringExtra(name)?.let(LocalDateTime::parse)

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
        fun intent(
            context: Context,
            reasons: Set<BlockReason>,
            scheduleUntil: LocalDateTime?,
            limitUntil: LocalDateTime?,
            until: LocalDateTime?
        ): Intent =
            Intent(context, BlockedActivity::class.java)
                .putExtra(EXTRA_REASONS, reasons.map { it.name }.toTypedArray())
                .putExtra(EXTRA_SCHEDULE_UNTIL, scheduleUntil?.toString())
                .putExtra(EXTRA_LIMIT_UNTIL, limitUntil?.toString())
                .putExtra(EXTRA_UNTIL, until?.toString())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
