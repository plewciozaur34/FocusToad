package com.plewciozaur34.focustoad.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton

/** [apps] is every app on the phone, or null while the list is still loading. */
@Composable
fun NfcScreen(
    apps: List<InstalledApp>?,
    chosen: Set<String>,
    nfcOn: Boolean,
    onNfcOnChange: (Boolean) -> Unit,
    isNight: Boolean,
    onToggleNight: () -> Unit,
    onChooseApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabScreen(R.string.tab_nfc, modifier) {
        ToadCard {
            Text(
                text = stringResource(if (nfcOn) R.string.nfc_status_on else R.string.nfc_status_off),
                style = MaterialTheme.typography.titleMedium
            )
            // Temporary: later the tag turns blocking off, and this button only turns it on.
            ToadButton(
                stringResource(if (nfcOn) R.string.nfc_turn_off else R.string.nfc_turn_on),
                onClick = { onNfcOnChange(!nfcOn) }
            )
        }
        ToadCard {
            Text(
                text = stringResource(R.string.nfc_apps_title),
                style = MaterialTheme.typography.titleMedium
            )
            // A chosen app that has since been uninstalled is not in the list, so it isn't shown.
            val chosenApps = apps?.filter { it.packageName in chosen }
            when {
                chosen.isEmpty() -> Text(stringResource(R.string.nfc_empty))
                chosenApps == null -> CircularProgressIndicator()
                chosenApps.isEmpty() -> Text(stringResource(R.string.nfc_empty))
                else -> chosenApps.forEach { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AppLabel(app)
                    }
                }
            }
            ToadButton(stringResource(R.string.choose_apps), onClick = onChooseApps)
        }
        // Temporary, until day and night follow the times in settings.
        ToadSecondaryButton(
            stringResource(if (isNight) R.string.temp_show_day else R.string.temp_show_night),
            onClick = onToggleNight
        )
    }
}
