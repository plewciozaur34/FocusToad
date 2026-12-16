package com.plewciozaur34.focustoad.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

/** The main action on a screen. */
@Composable
fun ToadButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    PixelPressable(
        onClick = onClick,
        colors = primaryButtonColors(),
        modifier = modifier,
        enabled = enabled
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

/** A less important action. */
@Composable
fun ToadSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    PixelPressable(
        onClick = onClick,
        colors = secondaryButtonColors(),
        modifier = modifier,
        enabled = enabled
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}
