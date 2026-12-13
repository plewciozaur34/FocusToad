package com.plewciozaur34.focustoad.ui.components

import android.text.format.DateFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R

// Below this height, for example with the phone held sideways, the clock does not fit.
private val MIN_CLOCK_HEIGHT = 500.dp

/**
 * A dialog with a clock for picking a time of day. [minutes] and the picked time are counted from
 * midnight. The clock has 12 or 24 hours, following the phone's setting. On a short screen, the
 * hours and minutes are typed in instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToadTimeDialog(minutes: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(
        initialHour = minutes / 60,
        initialMinute = minutes % 60,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    )
    // Read here, because inside the dialog this would be the dialog's own size.
    val height = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onPick(state.hour * 60 + state.minute) }) {
                Text(stringResource(R.string.time_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.time_cancel)) }
        },
        text = { if (height < MIN_CLOCK_HEIGHT) TimeInput(state) else TimePicker(state) },
        shape = MaterialTheme.shapes.large
    )
}
