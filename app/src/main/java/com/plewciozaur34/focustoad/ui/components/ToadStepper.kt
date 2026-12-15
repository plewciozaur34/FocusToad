package com.plewciozaur34.focustoad.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R

/**
 * A value between a minus and a plus button. [less] and [more] are what a screen reader says for
 * the buttons.
 */
@Composable
fun ToadStepper(
    value: String,
    @StringRes less: Int,
    @StringRes more: Int,
    onLess: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    lessEnabled: Boolean = true,
    moreEnabled: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToadIconButton(R.drawable.ic_remove, less, onClick = onLess, enabled = lessEnabled)
        Text(value, style = MaterialTheme.typography.titleMedium)
        ToadIconButton(R.drawable.ic_add, more, onClick = onMore, enabled = moreEnabled)
    }
}
