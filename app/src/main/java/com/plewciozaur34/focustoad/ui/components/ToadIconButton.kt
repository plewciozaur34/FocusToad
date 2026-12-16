package com.plewciozaur34.focustoad.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** A small square button that is only an icon. [description] is what a screen reader says for it. */
@Composable
fun ToadIconButton(
    @DrawableRes icon: Int,
    @StringRes description: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    PixelPressable(
        onClick = onClick,
        colors = secondaryButtonColors(),
        modifier = modifier,
        enabled = enabled,
        contentPadding = PaddingValues(4.dp)
    ) {
        Icon(painterResource(icon), contentDescription = stringResource(description))
    }
}
