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
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

/**
 * What you see instead of a blocked app: a full-screen picture with the text in a card on top.
 * A new random message is picked each time [timesReshown] changes, or day turns to night.
 */
@Composable
fun BlockedScreen(
    reason: BlockReason,
    timesReshown: Int,
    isNight: Boolean,
    onToggleNight: () -> Unit,
    onGoHome: () -> Unit
) {
    val messages = stringArrayResource(
        if (isNight) R.array.blocked_messages_night else R.array.blocked_messages_day
    )
    // Remembered, so the message doesn't change every time the screen is redrawn.
    val message = rememberSaveable(timesReshown, isNight) { messages.random() }
    val picture = if (isNight) R.drawable.blocked_night else R.drawable.blocked_day
    val (why, until) = when (reason) {
        BlockReason.NFC -> R.string.blocked_by_nfc to R.string.blocked_until_nfc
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
                Text(stringResource(until), textAlign = TextAlign.Center)
                ToadButton(stringResource(R.string.go_home), onClick = onGoHome)
                ToadSecondaryButton(
                    stringResource(
                        if (isNight) R.string.temp_show_day else R.string.temp_show_night
                    ),
                    onClick = onToggleNight
                )
            }
        }
    }
}

@Preview
@Composable
private fun BlockedScreenPreview() {
    FocusToadTheme {
        BlockedScreen(
            reason = BlockReason.NFC,
            timesReshown = 0,
            isNight = false,
            onToggleNight = {},
            onGoHome = {}
        )
    }
}
