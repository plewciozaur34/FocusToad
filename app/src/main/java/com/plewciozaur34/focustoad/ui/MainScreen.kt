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
import com.plewciozaur34.focustoad.blocking.canChangeNfcApp
import com.plewciozaur34.focustoad.blocking.isBlockActive
import com.plewciozaur34.focustoad.blocking.isPeriodActive
import com.plewciozaur34.focustoad.blocking.onlyStricter
import com.plewciozaur34.focustoad.limit.DailyLimit
import com.plewciozaur34.focustoad.limit.LIMIT_MAX_MINUTES
import com.plewciozaur34.focustoad.limit.readUsedToday
import com.plewciozaur34.focustoad.nfc.TagUiState
import com.plewciozaur34.focustoad.permissions.PermissionStep
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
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
    onSetUp: (PermissionStep) -> Unit = {},
    periods: List<SchedulePeriod> = emptyList(),
    onSavePeriod: (SchedulePeriod) -> Unit = {},
    onDeletePeriod: (id: Int) -> Unit = {},
    onPeriodEnabledChange: (id: Int, enabled: Boolean) -> Unit = { _, _ -> },
    limits: List<DailyLimit> = emptyList(),
    // The limits whose time has run out today. They can only be made stricter.
    lockedLimitIds: Set<Int> = emptySet(),
    onSaveLimit: (DailyLimit) -> Unit = {},
    onDeleteLimit: (id: Int) -> Unit = {},
    onLimitEnabledChange: (id: Int, enabled: Boolean) -> Unit = { _, _ -> }
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Nfc) }
    var choosingApps by rememberSaveable { mutableStateOf(false) }
    var inSettings by rememberSaveable { mutableStateOf(false) }
    // The schedule period open in the editor, with its unsaved changes, or null.
    var editing by rememberSaveable(stateSaver = PeriodSaver) {
        mutableStateOf<SchedulePeriod?>(null)
    }
    var choosingPeriodApps by rememberSaveable { mutableStateOf(false) }
    // The daily limit open in the editor, with its unsaved changes, or null.
    var editingLimit by rememberSaveable(stateSaver = LimitSaver) {
        mutableStateOf<DailyLimit?>(null)
    }
    var choosingLimitApps by rememberSaveable { mutableStateOf(false) }
    // Periods start and stop blocking as time passes.
    val now = rememberNow()
    val blockActive = isBlockActive(nfcOn, periods, now)
    val openSettings = {
        onOpenSettings()
        inSettings = true
    }

    val context = LocalContext.current
    // Previews in Android Studio have no phone to ask for its apps.
    val isPreview = LocalInspectionMode.current
    val usageAccess = PermissionStep.UsageAccess !in missing
    // null while the list is still loading. It is loaded again whenever an app list is
    // opened or closed, so newly installed apps show up.
    val installedApps by produceState<List<InstalledApp>?>(
        initialValue = null, choosingApps, choosingPeriodApps, choosingLimitApps
    ) {
        value = if (isPreview) emptyList() else loadInstalledApps(context)
    }

    // The app list takes over the whole screen, so the tab bar is not shown with it.
    if (choosingApps) {
        ChooseAppsScreen(
            apps = installedApps,
            chosen = nfcApps,
            lockedApps =
                if (canChangeNfcApp(blocked = false, nfcOn = nfcOn)) emptySet() else nfcApps,
            lockedText = if (nfcOn) R.string.choose_apps_locked else null,
            onAppChange = onNfcAppChange,
            onBack = { choosingApps = false }
        )
        return
    }

    val draft = editing
    if (draft != null) {
        // While the saved period is blocking, anything but added apps is left out of the draft.
        val saved = periods.find { it.id == draft.id }
        val blocking = saved != null && isPeriodActive(saved, now)
        val period = if (saved != null && blocking) onlyStricter(saved, draft) else draft
        if (choosingPeriodApps) {
            ChooseAppsScreen(
                apps = installedApps,
                chosen = period.apps,
                lockedApps = if (saved != null && blocking) saved.apps else emptySet(),
                lockedText = if (blocking) R.string.period_locked else null,
                onAppChange = { packageName, checked ->
                    // From the latest state, so quick taps don't undo each other.
                    editing = editing?.let {
                        it.copy(apps = if (checked) it.apps + packageName else it.apps - packageName)
                    }
                },
                onBack = { choosingPeriodApps = false }
            )
        } else {
            EditPeriodScreen(
                period = period,
                apps = installedApps,
                locked = blocking,
                onChange = { editing = it },
                onChooseApps = { choosingPeriodApps = true },
                onSave = {
                    // A second tap before the screen closes finds nothing left to save.
                    editing?.let(onSavePeriod)
                    editing = null
                },
                onDelete = {
                    onDeletePeriod(period.id)
                    editing = null
                },
                onBack = { editing = null }
            )
        }
        return
    }

    val limitDraft = editingLimit
    if (limitDraft != null) {
        // While the saved limit has run out, the draft can only make it stricter.
        val saved = limits.find { it.id == limitDraft.id }
        val locked = saved != null && saved.id in lockedLimitIds
        val limit = if (saved != null && locked) onlyStricter(saved, limitDraft) else limitDraft
        if (choosingLimitApps) {
            ChooseAppsScreen(
                apps = installedApps,
                chosen = limit.apps,
                lockedApps = if (saved != null && locked) saved.apps else emptySet(),
                lockedText = if (locked) R.string.limit_locked else null,
                onAppChange = { packageName, checked ->
                    // From the latest state, so quick taps don't undo each other.
                    editingLimit = editingLimit?.let {
                        it.copy(apps = if (checked) it.apps + packageName else it.apps - packageName)
                    }
                },
                onBack = { choosingLimitApps = false }
            )
        } else {
            EditLimitScreen(
                limit = limit,
                apps = installedApps,
                locked = locked,
                maxMinutes = if (saved != null && locked) saved.minutes else LIMIT_MAX_MINUTES,
                onChange = { editingLimit = it },
                onChooseApps = { choosingLimitApps = true },
                onSave = {
                    // What is shown, so a locked limit is only made stricter. A second tap before
                    // the screen closes finds nothing left to save.
                    if (editingLimit != null) onSaveLimit(limit)
                    editingLimit = null
                },
                onDelete = {
                    onDeleteLimit(limit.id)
                    editingLimit = null
                },
                onBack = { editingLimit = null }
            )
        }
        return
    }

    if (inSettings) {
        SettingsScreen(
            settings = settings,
            nfcOn = nfcOn,
            blockActive = blockActive,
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

    // Read only while the limit tab shows, again each minute and when usage access changes.
    // null until it has been read.
    val usedToday by produceState<Map<String, Long>?>(
        initialValue = null, selectedTab, now, usageAccess
    ) {
        if (selectedTab == MainTab.Limit && usageAccess) {
            value = if (isPreview) emptyMap() else readUsedToday(context)
        } else {
            // Or an old count, maybe yesterday's, would show for a moment on coming back.
            value = null
        }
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
                blockActive = blockActive,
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
            MainTab.Schedule -> ScheduleScreen(
                periods = periods,
                apps = installedApps,
                now = now,
                onAdd = { editing = SchedulePeriod() },
                onEdit = { editing = it },
                onEnabledChange = onPeriodEnabledChange,
                onOpenSettings = openSettings,
                modifier = modifier
            )
            MainTab.Limit -> LimitScreen(
                limits = limits,
                apps = installedApps,
                lockedIds = lockedLimitIds,
                today = now.dayOfWeek,
                usedMsByApp = usedToday,
                usageAccess = usageAccess,
                onAdd = { editingLimit = DailyLimit() },
                onEdit = { editingLimit = it },
                onEnabledChange = onLimitEnabledChange,
                onOpenSettings = openSettings,
                modifier = modifier
            )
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
