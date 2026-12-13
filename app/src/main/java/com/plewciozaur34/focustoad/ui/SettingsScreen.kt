package com.plewciozaur34.focustoad.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.blocking.canChangeBreakLength
import com.plewciozaur34.focustoad.blocking.canRequestReset
import com.plewciozaur34.focustoad.settings.BREAK_CHOICES
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadChoiceChips
import com.plewciozaur34.focustoad.ui.components.ToadConfirmDialog
import com.plewciozaur34.focustoad.ui.components.ToadScaffold
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadTimeDialog
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.LocalTime

/** The full-screen settings, opened with the gear on any tab. */
@Composable
fun SettingsScreen(
    settings: Settings,
    nfcOn: Boolean,
    onNightStartChange: (Int) -> Unit,
    onNightEndChange: (Int) -> Unit,
    onBreakMinutesChange: (Int) -> Unit,
    resetRequest: ResetRequest?,
    onRequestReset: () -> Unit,
    onCancelReset: () -> Unit,
    onBack: () -> Unit
) {
    // Makes the phone's back gesture return to the tabs instead of closing FocusToad.
    BackHandler(onBack = onBack)

    ToadScaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ToadSecondaryButton(stringResource(R.string.back), onClick = onBack)
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            NightCard(settings, onNightStartChange, onNightEndChange)
            BreakCard(settings.breakMinutes, nfcOn, onBreakMinutesChange)
            LostTagCard(nfcOn, resetRequest, onRequestReset, onCancelReset)
        }
    }
}

@Composable
private fun NightCard(
    settings: Settings,
    onStartChange: (Int) -> Unit,
    onEndChange: (Int) -> Unit
) {
    ToadCard {
        Text(
            text = stringResource(R.string.settings_night_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(stringResource(R.string.settings_night_text))
        TimeButton(R.string.settings_night_start, settings.nightStart, onStartChange)
        TimeButton(R.string.settings_night_end, settings.nightEnd, onEndChange)
    }
}

/** A button showing a time of day, which opens a clock to change it. */
@Composable
private fun TimeButton(label: Int, minutes: Int, onChange: (Int) -> Unit) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val time = timeText(LocalTime.of(minutes / 60, minutes % 60))
    ToadSecondaryButton(stringResource(label, time), onClick = { picking = true })
    if (picking) {
        ToadTimeDialog(
            minutes = minutes,
            onPick = {
                onChange(it)
                picking = false
            },
            onDismiss = { picking = false }
        )
    }
}

@Composable
private fun BreakCard(minutes: Int, nfcOn: Boolean, onChange: (Int) -> Unit) {
    val canChange = canChangeBreakLength(nfcOn)
    ToadCard {
        Text(
            text = stringResource(R.string.settings_break_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(stringResource(R.string.settings_break_text))
        ToadChoiceChips(
            choices = BREAK_CHOICES,
            selected = minutes,
            label = { stringResource(R.string.settings_break_choice, it) },
            onSelect = onChange,
            enabled = canChange
        )
        if (!canChange) Text(stringResource(R.string.settings_break_locked))
    }
}

/** Asks for, shows and cancels the lost-tag reset. */
@Composable
private fun LostTagCard(
    nfcOn: Boolean,
    requested: ResetRequest?,
    onRequest: () -> Unit,
    onCancel: () -> Unit
) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val canRequest = canRequestReset(nfcOn, requested)
    // Or a dialog hidden by a tag tap would open again by itself the next time blocking is on.
    LaunchedEffect(canRequest) { if (!canRequest) confirming = false }

    ToadCard {
        Text(
            text = stringResource(R.string.settings_lost_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(stringResource(R.string.settings_lost_text))
        if (requested != null) {
            ResetCountdown(requested)
            ToadSecondaryButton(stringResource(R.string.settings_lost_cancel), onClick = onCancel)
        } else {
            ToadSecondaryButton(
                stringResource(R.string.settings_lost_request),
                onClick = { confirming = true },
                enabled = canRequest
            )
            if (!nfcOn) Text(stringResource(R.string.settings_lost_off))
        }
    }

    if (confirming && canRequest) {
        ToadConfirmDialog(
            title = stringResource(R.string.lost_confirm_title),
            text = stringResource(R.string.lost_confirm_text),
            confirm = stringResource(R.string.lost_confirm_yes),
            dismiss = stringResource(R.string.lost_confirm_no),
            onConfirm = {
                confirming = false
                onRequest()
            },
            onDismiss = { confirming = false }
        )
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    FocusToadTheme {
        SettingsScreen(
            settings = Settings(), nfcOn = false, onNightStartChange = {},
            onNightEndChange = {}, onBreakMinutesChange = {}, resetRequest = null,
            onRequestReset = {}, onCancelReset = {}, onBack = {}
        )
    }
}
