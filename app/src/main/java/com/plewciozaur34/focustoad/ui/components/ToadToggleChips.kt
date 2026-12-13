package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A row of choices where any number can be selected. Wraps onto more lines if needed. */
@Composable
fun <T> ToadToggleChips(
    choices: List<T>,
    selected: Set<T>,
    label: @Composable (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { choice ->
            FilterChip(
                selected = choice in selected,
                onClick = { onToggle(choice) },
                enabled = enabled,
                label = { Text(label(choice)) },
                shape = MaterialTheme.shapes.medium
            )
        }
    }
}
