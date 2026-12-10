package com.plewciozaur34.focustoad.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton

@Composable
fun NfcScreen(
    isNight: Boolean,
    onToggleNight: () -> Unit,
    onChooseApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabScreen(R.string.tab_nfc, modifier) {
        ToadCard {
            Text(stringResource(R.string.nfc_empty))
            ToadButton(stringResource(R.string.choose_apps), onClick = onChooseApps)
        }
        // Temporary, until day and night follow the times in settings.
        ToadSecondaryButton(
            stringResource(if (isNight) R.string.temp_show_day else R.string.temp_show_night),
            onClick = onToggleNight
        )
    }
}
