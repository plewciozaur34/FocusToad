package com.plewciozaur34.focustoad.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.schedule.NEW_PERIOD_ID
import com.plewciozaur34.focustoad.schedule.PeriodProblem
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import com.plewciozaur34.focustoad.schedule.periodProblems
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadConfirmDialog
import com.plewciozaur34.focustoad.ui.components.ToadScaffold
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadTextField
import com.plewciozaur34.focustoad.ui.components.ToadToggleChips
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.DayOfWeek

private const val NAME_LIMIT = 40

/**
 * A full screen for a new or existing schedule period. Changes are kept only when Save is pressed;
 * going back throws them away. [apps] is null while the phone's apps are still loading. While
 * [locked], which is when the period is blocking, only apps can be added to it.
 */
@Composable
fun EditPeriodScreen(
    period: SchedulePeriod,
    apps: List<InstalledApp>?,
    locked: Boolean,
    onChange: (SchedulePeriod) -> Unit,
    onChooseApps: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    // Makes the phone's back gesture return to the tabs instead of closing FocusToad.
    BackHandler(onBack = onBack)

    val isNew = period.id == NEW_PERIOD_ID
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }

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
                text = stringResource(
                    if (isNew) R.string.period_new_title else R.string.period_edit_title
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (locked) Text(stringResource(R.string.period_locked))
            ToadCard {
                ToadTextField(
                    value = period.name,
                    onValueChange = { onChange(period.copy(name = it.take(NAME_LIMIT))) },
                    label = stringResource(R.string.period_name),
                    enabled = !locked
                )
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.period_days),
                    style = MaterialTheme.typography.titleMedium
                )
                ToadToggleChips(
                    choices = DayOfWeek.entries,
                    selected = period.days,
                    label = { dayName(it) },
                    onToggle = { day ->
                        val days = if (day in period.days) period.days - day else period.days + day
                        onChange(period.copy(days = days))
                    },
                    enabled = !locked
                )
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.period_time),
                    style = MaterialTheme.typography.titleMedium
                )
                TimeButton(R.string.period_start, period.startMinutes, enabled = !locked) {
                    onChange(period.copy(startMinutes = it))
                }
                TimeButton(R.string.period_end, period.endMinutes, enabled = !locked) {
                    onChange(period.copy(endMinutes = it))
                }
                if (period.isOvernight) Text(stringResource(R.string.period_overnight))
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.period_apps),
                    style = MaterialTheme.typography.titleMedium
                )
                if (apps == null) {
                    CircularProgressIndicator()
                } else {
                    apps.filter { it.packageName in period.apps }.forEach { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AppLabel(app)
                        }
                    }
                }
                ToadSecondaryButton(stringResource(R.string.choose_apps), onClick = onChooseApps)
            }
            val problems = periodProblems(period, apps?.map { it.packageName }?.toSet())
            problems.forEach { problem ->
                Text(
                    stringResource(
                        when (problem) {
                            PeriodProblem.NoDays -> R.string.period_problem_days
                            PeriodProblem.SameTimes -> R.string.period_problem_times
                            PeriodProblem.NoApps -> R.string.period_problem_apps
                        }
                    )
                )
            }
            ToadButton(
                stringResource(R.string.period_save),
                onClick = onSave,
                enabled = problems.isEmpty()
            )
            if (!isNew && !locked) {
                ToadSecondaryButton(
                    stringResource(R.string.period_delete),
                    onClick = { confirmingDelete = true }
                )
            }
        }
    }

    // Or a dialog hidden by the period starting would open again by itself when it ends.
    LaunchedEffect(locked) { if (locked) confirmingDelete = false }

    if (confirmingDelete && !locked) {
        ToadConfirmDialog(
            title = stringResource(R.string.period_delete_title),
            text = stringResource(R.string.period_delete_text),
            confirm = stringResource(R.string.period_delete_yes),
            dismiss = stringResource(R.string.period_delete_no),
            onConfirm = {
                confirmingDelete = false
                onDelete()
            },
            onDismiss = { confirmingDelete = false }
        )
    }
}

@Preview
@Composable
private fun EditPeriodScreenPreview() {
    FocusToadTheme {
        EditPeriodScreen(
            period = SchedulePeriod(), apps = emptyList(), locked = false, onChange = {},
            onChooseApps = {}, onSave = {}, onDelete = {}, onBack = {}
        )
    }
}
