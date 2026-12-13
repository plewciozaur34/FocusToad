package com.plewciozaur34.focustoad.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.blocking.canToggleApp
import com.plewciozaur34.focustoad.ui.components.ToadCheckCard
import com.plewciozaur34.focustoad.ui.components.ToadScaffold
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton

/**
 * A full-screen list of the apps on the phone, where you tick the ones to block.
 * [apps] is null while the list is still loading. Apps in [lockedApps] cannot be unticked, because
 * they are being blocked, and [lockedText] says why.
 */
@Composable
fun ChooseAppsScreen(
    apps: List<InstalledApp>?,
    chosen: Set<String>,
    lockedApps: Set<String> = emptySet(),
    @StringRes lockedText: Int? = null,
    onAppChange: (packageName: String, checked: Boolean) -> Unit,
    onBack: () -> Unit
) {
    // Makes the phone's back gesture return to the tabs instead of closing FocusToad.
    BackHandler(onBack = onBack)

    ToadScaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ToadSecondaryButton(
                stringResource(R.string.back),
                onClick = onBack,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = stringResource(R.string.choose_apps),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            lockedText?.let { Text(stringResource(it)) }

            if (apps == null) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                // A LazyColumn only draws the rows on screen, so a long list stays smooth.
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        val checked = app.packageName in chosen
                        ToadCheckCard(
                            checked = checked,
                            onCheckedChange = { onAppChange(app.packageName, it) },
                            enabled = canToggleApp(app.packageName, checked, lockedApps)
                        ) {
                            AppLabel(app)
                        }
                    }
                }
            }
        }
    }
}
