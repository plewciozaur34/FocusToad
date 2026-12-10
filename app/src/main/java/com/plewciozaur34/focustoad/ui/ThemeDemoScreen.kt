package com.plewciozaur34.focustoad.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadTab
import com.plewciozaur34.focustoad.ui.components.ToadTabBar
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

private val tabs = listOf(
    ToadTab(R.string.tab_nfc, R.drawable.ic_tab_nfc),
    ToadTab(R.string.tab_schedule, R.drawable.ic_tab_schedule),
    ToadTab(R.string.tab_limit, R.drawable.ic_tab_limit)
)

/** Temporary screen that shows the theme. The three-tab layout will replace it. */
@Composable
fun ThemeDemoScreen(isNight: Boolean, onToggleNight: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ToadTabBar(tabs, selectedTab, onSelect = { selectedTab = it })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            ToadCard {
                Text(
                    text = stringResource(R.string.demo_card_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(stringResource(R.string.demo_card_body))
                Text(
                    text = stringResource(
                        R.string.demo_selected_tab,
                        stringResource(tabs[selectedTab].label)
                    ),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            ToadButton(stringResource(R.string.demo_main_button), onClick = {})
            ToadSecondaryButton(stringResource(R.string.demo_secondary_button), onClick = {})
            ToadButton(
                stringResource(R.string.demo_disabled_button),
                onClick = {},
                enabled = false
            )
            ToadSecondaryButton(
                stringResource(
                    if (isNight) R.string.demo_show_day else R.string.demo_show_night
                ),
                onClick = onToggleNight
            )
        }
    }
}

@Preview
@Composable
private fun ThemeDemoDayPreview() {
    FocusToadTheme(isNight = false) {
        ThemeDemoScreen(isNight = false, onToggleNight = {})
    }
}

@Preview
@Composable
private fun ThemeDemoNightPreview() {
    FocusToadTheme(isNight = true) {
        ThemeDemoScreen(isNight = true, onToggleNight = {})
    }
}
