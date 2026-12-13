package com.plewciozaur34.focustoad.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadTimeDialog

/**
 * A button showing a time of day, which opens a clock to change it. [label] has a place for the
 * time, and [minutes] is counted from midnight.
 */
@Composable
fun TimeButton(
    @StringRes label: Int,
    minutes: Int,
    enabled: Boolean = true,
    onChange: (Int) -> Unit
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    ToadSecondaryButton(
        stringResource(label, timeText(minutes)),
        onClick = { picking = true },
        enabled = enabled
    )
    // Closes an open clock if the time gets locked, so it doesn't come back by itself later.
    LaunchedEffect(enabled) { if (!enabled) picking = false }
    if (picking && enabled) {
        ToadTimeDialog(
            minutes = minutes,
            onPick = {
                onChange(it)
                picking = false
            },
            onDismiss = { picking = false }
        )
    }
}
