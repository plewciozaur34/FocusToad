package com.plewciozaur34.focustoad.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.blocking.countsFromRestart
import com.plewciozaur34.focustoad.blocking.currentMoment
import com.plewciozaur34.focustoad.blocking.hoursAndMinutes
import com.plewciozaur34.focustoad.blocking.isClockAutomatic
import com.plewciozaur34.focustoad.blocking.resetRemainingMs
import kotlinx.coroutines.delay

private const val CHECK_MS = 1000L

private data class Countdown(val remainingMs: Long, val fromRestart: Boolean)

/** How long the lost-tag reset [request] has left, kept up to date on screen. */
@Composable
fun ResetCountdown(request: ResetRequest) {
    val context = LocalContext.current
    fun now(): Countdown {
        val moment = currentMoment(context)
        val automatic = isClockAutomatic(context)
        return Countdown(
            remainingMs = resetRemainingMs(request, moment, automatic),
            fromRestart = countsFromRestart(request, moment, automatic)
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val countdown by produceState(now(), request, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = now()
                delay(CHECK_MS)
            }
        }
    }
    val (hours, minutes) = hoursAndMinutes(countdown.remainingMs)
    Text(stringResource(R.string.lost_countdown, hours, minutes))
    if (countdown.fromRestart) {
        // Turning automatic time on only helps if the clock was right when the reset was asked for.
        Text(
            stringResource(
                if (request.clockWasAutomatic) R.string.lost_clock_manual
                else R.string.lost_clock_manual_when_asked
            )
        )
    }
}
