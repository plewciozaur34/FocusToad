package com.plewciozaur34.focustoad.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.blocking.BreakStatus
import com.plewciozaur34.focustoad.blocking.EmergencyBreak
import com.plewciozaur34.focustoad.blocking.breakStatus
import com.plewciozaur34.focustoad.blocking.canStartBreak
import com.plewciozaur34.focustoad.blocking.currentMoment
import com.plewciozaur34.focustoad.blocking.showsBreak
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadConfirmDialog
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay

private const val CHECK_MS = 1000L

/** Starts, shows and ends the emergency break. [blockActive] is whether anything is blocked. */
@Composable
fun BreakCard(
    lastBreak: EmergencyBreak?,
    blockActive: Boolean,
    minutes: Int,
    onStart: () -> Unit,
    onEnd: () -> Unit
) {
    val status = rememberBreakStatus(lastBreak)
    var confirming by rememberSaveable { mutableStateOf(false) }
    val canStart = canStartBreak(status, blockActive)
    // Or a dialog hidden by a tag tap would open again by itself the next time blocking is on.
    LaunchedEffect(canStart) { if (!canStart) confirming = false }
    if (!showsBreak(status, blockActive)) return

    ToadCard {
        Text(
            text = stringResource(R.string.settings_break_title),
            style = MaterialTheme.typography.titleMedium
        )
        when (status) {
            is BreakStatus.Running -> {
                val endsAt = Instant.ofEpochMilli(System.currentTimeMillis() + status.remainingMs)
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
                Text(stringResource(R.string.break_running, timeText(endsAt)))
                ToadSecondaryButton(stringResource(R.string.break_end), onClick = onEnd)
            }
            BreakStatus.Available -> {
                Text(stringResource(R.string.break_available, minutes))
                ToadSecondaryButton(
                    stringResource(R.string.break_take),
                    onClick = { confirming = true }
                )
            }
            BreakStatus.Used -> Text(stringResource(R.string.break_used))
        }
    }

    if (confirming && canStart) {
        ToadConfirmDialog(
            title = stringResource(R.string.break_confirm_title),
            text = stringResource(R.string.break_confirm_text, minutes),
            confirm = stringResource(R.string.break_confirm_yes),
            dismiss = stringResource(R.string.break_confirm_no),
            onConfirm = {
                confirming = false
                onStart()
            },
            onDismiss = { confirming = false }
        )
    }
}

/** Kept up to date while the screen is showing, as breaks end and midnight passes. */
@Composable
private fun rememberBreakStatus(lastBreak: EmergencyBreak?): BreakStatus {
    val context = LocalContext.current
    fun now() = breakStatus(lastBreak, currentMoment(context), ZoneId.systemDefault())
    val lifecycleOwner = LocalLifecycleOwner.current
    val status by produceState(now(), lastBreak, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = now()
                delay(CHECK_MS)
            }
        }
    }
    return status
}
