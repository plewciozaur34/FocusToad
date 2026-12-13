package com.plewciozaur34.focustoad.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.blocking.canChangeBreakLength
import com.plewciozaur34.focustoad.settings.BREAK_CHOICES
import com.plewciozaur34.focustoad.settings.Settings
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadChoiceChips
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadTimeDialog
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** The full-screen settings, opened with the gear on any tab. */
@Composable
fun SettingsScreen(
    settings: Settings,
    nfcOn: Boolean,
    onNightStartChange: (Int) -> Unit,
    onNightEndChange: (Int) -> Unit,
    onBreakMinutesChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    // Makes the phone's back gesture return to the tabs instead of closing FocusToad.
    BackHandler(onBack = onBack)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
            LostTagCard()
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
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a"
    val time = LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofPattern(pattern))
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

/** The lost-tag reset is not built yet, so its button is greyed out. */
@Composable
private fun LostTagCard() {
    ToadCard {
        Text(
            text = stringResource(R.string.settings_lost_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(stringResource(R.string.settings_lost_text))
        ToadSecondaryButton(
            stringResource(R.string.settings_lost_request),
            onClick = {},
            enabled = false
        )
        Text(stringResource(R.string.settings_not_yet))
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    FocusToadTheme {
        SettingsScreen(
            settings = Settings(), nfcOn = false, onNightStartChange = {},
            onNightEndChange = {}, onBreakMinutesChange = {}, onBack = {}
        )
    }
}
