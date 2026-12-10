package com.plewciozaur34.focustoad.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.apps.InstalledApp

/** An app's icon and name. Put it inside a Row. */
@Composable
fun AppLabel(app: InstalledApp) {
    app.icon?.let {
        // No description, because the name next to it already says what the app is.
        Image(it, contentDescription = null, modifier = Modifier.size(40.dp))
    }
    Text(app.name)
}
