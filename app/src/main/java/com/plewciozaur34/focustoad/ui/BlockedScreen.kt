package com.plewciozaur34.focustoad.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.blocking.BlockReason
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

/**
 * What you see instead of a blocked app: a full-screen picture with the text in a card on top.
 * A new random message is picked each time [timesReshown] changes. It comes from the day or night
 * list, whichever fits now.
 */
@Composable
fun BlockedScreen(
    reason: BlockReason,
    until: LocalDateTime?,
    now: LocalDateTime,
    timesReshown: Int,
    isNight: Boolean,
    onGoHome: () -> Unit
) {
    val messages = stringArrayResource(
        if (isNight) R.array.blocked_messages_night else R.array.blocked_messages_day
    )
    // A number is remembered, not the message. That way the message stays the same when the screen
    // is redrawn, and still comes from the right list if night has started or ended meanwhile.
    val pick = rememberSaveable(timesReshown) { Random.nextInt(Int.MAX_VALUE) }
    val message = messages[pick % messages.size]
    val picture = if (isNight) R.drawable.blocked_night else R.drawable.blocked_day
    val why = when (reason) {
        BlockReason.NFC -> R.string.blocked_by_nfc
        BlockReason.SCHEDULE -> R.string.blocked_by_schedule
        BlockReason.NFC_AND_SCHEDULE -> R.string.blocked_by_both
    }

    Box(Modifier.fillMaxSize()) {
        // Fills the whole screen. Crop trims the edges instead of leaving empty bars.
        Image(
            painterResource(picture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(24.dp)
        ) {
            // A card keeps the text readable, whatever the picture looks like.
            ToadCard {
                Text(
                    message,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Text(stringResource(why), textAlign = TextAlign.Center)
                Text(untilText(reason, until, now.toLocalDate()), textAlign = TextAlign.Center)
                ToadButton(stringResource(R.string.go_home), onClick = onGoHome)
            }
        }
    }
}

/** When the app can be used again. */
@Composable
private fun untilText(reason: BlockReason, until: LocalDateTime?, today: LocalDate): String = when {
    reason == BlockReason.NFC -> stringResource(R.string.blocked_until_nfc)
    until == null -> stringResource(R.string.blocked_until_never)
    reason == BlockReason.SCHEDULE ->
        stringResource(R.string.blocked_until_schedule, whenText(until, today))
    else -> stringResource(R.string.blocked_until_both, whenText(until, today))
}

/** For example "at 17:00", "tomorrow at 07:00" or "on Fri at 07:00". */
@Composable
private fun whenText(end: LocalDateTime, today: LocalDate): String {
    val time = timeText(end.toLocalTime())
    return when (end.toLocalDate()) {
        today -> stringResource(R.string.when_today, time)
        today.plusDays(1) -> stringResource(R.string.when_tomorrow, time)
        else -> stringResource(R.string.when_day, dayName(end.dayOfWeek), time)
    }
}

@Preview
@Composable
private fun BlockedScreenPreview() {
    FocusToadTheme {
        BlockedScreen(
            reason = BlockReason.NFC,
            until = null,
            now = LocalDateTime.now(),
            timesReshown = 0,
            isNight = false,
            onGoHome = {}
        )
    }
}
