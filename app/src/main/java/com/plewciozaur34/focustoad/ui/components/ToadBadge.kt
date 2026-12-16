package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors
import com.plewciozaur34.focustoad.ui.theme.pixelUnits

/** A small gold label that stands out, for example "Blocking now". */
@Composable
fun ToadBadge(text: String, modifier: Modifier = Modifier) {
    val pixel = LocalPixelColors.current
    Text(
        text = text,
        modifier = modifier
            .pixelBox(fill = pixel.gold, outline = pixel.outline, steps = 1)
            .padding(pixelUnits(1))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = pixel.onGold,
        style = MaterialTheme.typography.labelLarge
    )
}
