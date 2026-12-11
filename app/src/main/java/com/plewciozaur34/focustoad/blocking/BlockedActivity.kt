package com.plewciozaur34.focustoad.blocking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.plewciozaur34.focustoad.ui.BlockedScreen
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

private const val EXTRA_REASON = "reason"

/** Covers a blocked app. */
class BlockedActivity : ComponentActivity() {
    /** Goes up each time another app is blocked while this screen already exists. */
    private var timesReshown by mutableIntStateOf(0)

    /** Why the app is blocked. Changes if this screen is reused for another block. */
    private var reason by mutableStateOf(BlockReason.NFC)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        reason = reasonOf(intent)
        setContent {
            // Temporary switch, until day and night follow the times in settings.
            var isNight by rememberSaveable { mutableStateOf(false) }
            // Going back would return to the blocked app, so it goes home instead.
            BackHandler { goHome() }
            FocusToadTheme(isNight = isNight) {
                BlockedScreen(
                    reason = reason,
                    timesReshown = timesReshown,
                    isNight = isNight,
                    onToggleNight = { isNight = !isNight },
                    onGoHome = ::goHome
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Keeps the newest intent, so recreating the screen (for example by rotating the
        // phone) still shows the latest reason.
        setIntent(intent)
        reason = reasonOf(intent)
        timesReshown++
    }

    /** An unknown or missing reason falls back to NFC instead of crashing. */
    private fun reasonOf(intent: Intent): BlockReason =
        BlockReason.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_REASON) }
            ?: BlockReason.NFC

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
        fun intent(context: Context, reason: BlockReason): Intent =
            Intent(context, BlockedActivity::class.java)
                .putExtra(EXTRA_REASON, reason.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
