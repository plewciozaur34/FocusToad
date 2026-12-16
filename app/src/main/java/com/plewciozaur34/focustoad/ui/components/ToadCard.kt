package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors
import com.plewciozaur34.focustoad.ui.theme.pixelUnits

/** The pixel box behind a card: outlined, with stepped corners and no shadow. */
@Composable
internal fun Modifier.cardBox(): Modifier = pixelBox(
    fill = MaterialTheme.colorScheme.surfaceContainer,
    outline = LocalPixelColors.current.outline
)

/** A full-width box that groups related content, stacked top to bottom. */
@Composable
fun ToadCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .cardBox()
                // Clear of the outline.
                .padding(pixelUnits(1))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}
