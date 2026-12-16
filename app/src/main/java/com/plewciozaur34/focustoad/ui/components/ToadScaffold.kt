package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors

/**
 * The frame of a full screen: one plain color behind the screen, the same as the blocked screen's
 * background by day or night.
 */
@Composable
fun ToadScaffold(
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = bottomBar,
        containerColor = LocalPixelColors.current.screen,
        contentColor = MaterialTheme.colorScheme.onBackground,
        content = content
    )
}
