package com.plewciozaur34.focustoad.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/**
 * A dialog that asks before doing something. [dismiss] is on the right, where the thumb goes first,
 * so doing it takes a moment of thought.
 */
@Composable
fun ToadConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    dismiss: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        // AlertDialog puts its "confirm" slot on the right and its "dismiss" slot on the left, so
        // the two are swapped here.
        confirmButton = { TextButton(onClick = onDismiss) { Text(dismiss) } },
        dismissButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        shape = MaterialTheme.shapes.large
    )
}
