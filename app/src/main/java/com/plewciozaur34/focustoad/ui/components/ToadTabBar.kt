package com.plewciozaur34.focustoad.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors
import com.plewciozaur34.focustoad.ui.theme.pixelUnits

data class ToadTab(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int
)

// How much higher the selected tab stands, in pixel units.
private const val RAISE_UNITS = 3

/**
 * The bar of tabs at the bottom of the screen. Each tab is a pixel box; the selected one is gold
 * and stands higher than the others.
 */
@Composable
fun ToadTabBar(
    tabs: List<ToadTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val pixel = LocalPixelColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            val content = if (selected) pixel.onGold else colors.onSurfaceVariant
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pixelBox(
                        fill = if (selected) pixel.gold else colors.surfaceContainerHighest,
                        outline = pixel.outline
                    )
                    // Keeps the tap ripple inside the stepped corners.
                    .clip(MaterialTheme.shapes.large)
                    .selectable(
                        selected = selected,
                        onClick = { onSelect(index) },
                        role = Role.Tab
                    )
                    .padding(
                        top = 6.dp + if (selected) pixelUnits(RAISE_UNITS) else 0.dp,
                        bottom = 6.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // The label already names the tab, so the icon needs no description.
                Icon(painterResource(tab.icon), contentDescription = null, tint = content)
                Text(
                    stringResource(tab.label),
                    color = content,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
        }
    }
}
