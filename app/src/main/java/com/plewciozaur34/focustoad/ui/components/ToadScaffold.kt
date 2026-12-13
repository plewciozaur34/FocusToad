package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.ui.theme.LocalIsNight

/** The frame of a full screen: the day or night background picture, with the screen on top. */
@Composable
fun ToadScaffold(
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val picture = if (LocalIsNight.current) R.drawable.background_night else R.drawable.background_day
    Box(Modifier.fillMaxSize()) {
        // Fills the whole screen. Crop trims the edges instead of leaving empty bars.
        Image(
            painterResource(picture),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = bottomBar,
            // See-through, so the picture shows. The text color then has to be given.
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content
        )
    }
}
