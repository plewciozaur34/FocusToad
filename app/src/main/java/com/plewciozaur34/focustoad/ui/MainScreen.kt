package com.plewciozaur34.focustoad.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.ui.components.ToadTab
import com.plewciozaur34.focustoad.ui.components.ToadTabBar
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

/** The three tabs, in the order they appear in the bar. */
private enum class MainTab(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Nfc(R.string.tab_nfc, R.drawable.ic_tab_nfc),
    Schedule(R.string.tab_schedule, R.drawable.ic_tab_schedule),
    Limit(R.string.tab_limit, R.drawable.ic_tab_limit)
}

/** The tab bar at the bottom, with the selected tab's screen above it. */
@Composable
fun MainScreen(isNight: Boolean, onToggleNight: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Nfc) }
    var choosingApps by rememberSaveable { mutableStateOf(false) }

    // The app list takes over the whole screen, so the tab bar is not shown with it.
    if (choosingApps) {
        ChooseAppsScreen(onBack = { choosingApps = false })
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ToadTabBar(
                tabs = MainTab.entries.map { ToadTab(it.label, it.icon) },
                selectedIndex = selectedTab.ordinal,
                onSelect = { selectedTab = MainTab.entries[it] }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            MainTab.Nfc -> NfcScreen(
                isNight = isNight,
                onToggleNight = onToggleNight,
                onChooseApps = { choosingApps = true },
                modifier = modifier
            )
            MainTab.Schedule -> ScheduleScreen(modifier)
            MainTab.Limit -> LimitScreen(modifier)
        }
    }
}

@Preview
@Composable
private fun MainScreenDayPreview() {
    FocusToadTheme(isNight = false) {
        MainScreen(isNight = false, onToggleNight = {})
    }
}

@Preview
@Composable
private fun MainScreenNightPreview() {
    FocusToadTheme(isNight = true) {
        MainScreen(isNight = true, onToggleNight = {})
    }
}
