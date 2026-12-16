package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.plewciozaur34.focustoad.ui.theme.pixelUnits

/** How many blocks the usage bar has. */
const val USAGE_BLOCKS = 10

/**
 * How many of [blocks] are filled after [used] of [total] minutes. A block fills only once its
 * whole share is used, so the bar is full exactly when the time has run out.
 */
fun filledBlocks(used: Int, total: Int, blocks: Int = USAGE_BLOCKS): Int =
    if (total <= 0) blocks else (used.toLong() * blocks / total).toInt().coerceIn(0, blocks)

/**
 * A row of [USAGE_BLOCKS] blocks that fill up as [used] of [total] minutes are used. Only a picture:
 * the text next to it says the same for a screen reader.
 */
@Composable
fun ToadUsageBar(used: Int, total: Int, modifier: Modifier = Modifier) {
    val filled = filledBlocks(used, total)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(pixelUnits(1))
    ) {
        repeat(USAGE_BLOCKS) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(pixelUnits(3))
                    .background(
                        if (index < filled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}
