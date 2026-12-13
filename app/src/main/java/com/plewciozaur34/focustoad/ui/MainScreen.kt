package com.plewciozaur34.focustoad.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.apps.loadInstalledApps
import com.plewciozaur34.focustoad.blocking.EmergencyBreak
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.nfc.TagUiState
import com.plewciozaur34.focustoad.permissions.PermissionStep
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.ui.components.ToadScaffold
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
fun MainScreen(
    nfcApps: Set<String>,
    onNfcAppChange: (packageName: String, blocked: Boolean) -> Unit,
    nfcOn: Boolean,
    onNfcOnChange: (Boolean) -> Unit,
    tag: TagUiState,
    onRegisterTag: () -> Unit,
    onCancelRegisterTag: () -> Unit,
    lastBreak: EmergencyBreak? = null,
    onStartBreak: () -> Unit = {},
    onEndBreak: () -> Unit = {},
    resetRequest: ResetRequest? = null,
    onRequestReset: () -> Unit = {},
    onCancelReset: () -> Unit = {},
    settings: Settings = Settings(),
    onNightStartChange: (Int) -> Unit = {},
    onNightEndChange: (Int) -> Unit = {},
    onBreakMinutesChange: (Int) -> Unit = {},
    // Called when the settings screen is opened.
    onOpenSettings: () -> Unit = {},
    missing: List<PermissionStep> = emptyList(),
    onSetUp: (PermissionStep) -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Nfc) }
    var choosingApps by rememberSaveable { mutableStateOf(false) }
    var inSettings by rememberSaveable { mutableStateOf(false) }
    val openSettings = {
        onOpenSettings()
        inSettings = true
    }

    val context = LocalContext.current
    // Previews in Android Studio have no phone to ask for its apps.
    val isPreview = LocalInspectionMode.current
    // null while the list is still loading. It is loaded again whenever the app list is
    // opened or closed, so newly installed apps show up.
    val installedApps by produceState<List<InstalledApp>?>(initialValue = null, choosingApps) {
        value = if (isPreview) emptyList() else loadInstalledApps(context)
    }

    // The app list takes over the whole screen, so the tab bar is not shown with it.
    if (choosingApps) {
        ChooseAppsScreen(
            apps = installedApps,
            chosen = nfcApps,
            nfcOn = nfcOn,
            onAppChange = onNfcAppChange,
            onBack = { choosingApps = false }
        )
        return
    }

    if (inSettings) {
        SettingsScreen(
            settings = settings,
            nfcOn = nfcOn,
            onNightStartChange = onNightStartChange,
            onNightEndChange = onNightEndChange,
            onBreakMinutesChange = onBreakMinutesChange,
            resetRequest = resetRequest,
            onRequestReset = onRequestReset,
            onCancelReset = onCancelReset,
            onBack = { inSettings = false }
        )
        return
    }

    ToadScaffold(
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
                apps = installedApps,
                chosen = nfcApps,
                nfcOn = nfcOn,
                onNfcOnChange = onNfcOnChange,
                tag = tag,
                onRegisterTag = onRegisterTag,
                onCancelRegisterTag = onCancelRegisterTag,
                lastBreak = lastBreak,
                breakMinutes = settings.breakMinutes,
                onStartBreak = onStartBreak,
                onEndBreak = onEndBreak,
                resetRequest = resetRequest,
                onChooseApps = { choosingApps = true },
                missing = missing,
                onSetUp = onSetUp,
                onOpenSettings = openSettings,
                modifier = modifier
            )
            MainTab.Schedule -> ScheduleScreen(openSettings, modifier)
            MainTab.Limit -> LimitScreen(openSettings, modifier)
        }
    }
}

@Preview
@Composable
private fun MainScreenDayPreview() {
    FocusToadTheme(isNight = false) {
        MainScreen(
            nfcApps = emptySet(), onNfcAppChange = { _, _ -> },
            nfcOn = false, onNfcOnChange = {}, tag = TagUiState(),
            onRegisterTag = {}, onCancelRegisterTag = {}
        )
    }
}

@Preview
@Composable
private fun MainScreenNightPreview() {
    FocusToadTheme(isNight = true) {
        MainScreen(
            nfcApps = emptySet(), onNfcAppChange = { _, _ -> },
            nfcOn = true, onNfcOnChange = {}, tag = TagUiState(registered = true),
            onRegisterTag = {}, onCancelRegisterTag = {}
        )
    }
}
