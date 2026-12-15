package com.plewciozaur34.focustoad.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.limit.DailyLimit
import com.plewciozaur34.focustoad.limit.LIMIT_MAX_MINUTES
import com.plewciozaur34.focustoad.limit.LIMIT_MIN_MINUTES
import com.plewciozaur34.focustoad.limit.LimitProblem
import com.plewciozaur34.focustoad.limit.NEW_LIMIT_ID
import com.plewciozaur34.focustoad.limit.limitProblems
import com.plewciozaur34.focustoad.limit.stepLimitMinutes
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadConfirmDialog
import com.plewciozaur34.focustoad.ui.components.ToadScaffold
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadStepper
import com.plewciozaur34.focustoad.ui.components.ToadTextField
import com.plewciozaur34.focustoad.ui.components.ToadToggleChips
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import java.time.DayOfWeek

private const val NAME_LIMIT = 40

/**
 * A full screen for a new or existing daily limit. Changes are kept only when Save is pressed;
 * going back throws them away. [apps] is null while the phone's apps are still loading. While
 * [locked], which is when its time has run out today, apps and days can only be added and the time
 * can only go down, to at most [maxMinutes].
 */
@Composable
fun EditLimitScreen(
    limit: DailyLimit,
    apps: List<InstalledApp>?,
    locked: Boolean,
    maxMinutes: Int,
    onChange: (DailyLimit) -> Unit,
    onChooseApps: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    // Makes the phone's back gesture return to the tabs instead of closing FocusToad.
    BackHandler(onBack = onBack)

    val isNew = limit.id == NEW_LIMIT_ID
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }
    val step = { change: Int ->
        onChange(limit.copy(minutes = stepLimitMinutes(limit.minutes, change, maxMinutes)))
    }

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
                    if (isNew) R.string.limit_new_title else R.string.limit_edit_title
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (locked) Text(stringResource(R.string.limit_locked))
            ToadCard {
                ToadTextField(
                    value = limit.name,
                    onValueChange = { onChange(limit.copy(name = it.take(NAME_LIMIT))) },
                    label = stringResource(R.string.limit_name),
                    enabled = !locked
                )
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.limit_days),
                    style = MaterialTheme.typography.titleMedium
                )
                ToadToggleChips(
                    choices = DayOfWeek.entries,
                    selected = limit.days,
                    label = { dayName(it) },
                    // While locked, a day that is taken away comes straight back.
                    onToggle = { day ->
                        val days = if (day in limit.days) limit.days - day else limit.days + day
                        onChange(limit.copy(days = days))
                    }
                )
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.limit_time),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = durationText(limit.minutes),
                    style = MaterialTheme.typography.headlineSmall
                )
                ToadStepper(
                    value = stringResource(R.string.duration_hours, limit.minutes / 60),
                    less = R.string.limit_hours_less,
                    more = R.string.limit_hours_more,
                    onLess = { step(-60) },
                    onMore = { step(60) },
                    // A whole hour has to fit, so the minutes are not changed too.
                    lessEnabled = limit.minutes - 60 >= LIMIT_MIN_MINUTES,
                    moreEnabled = limit.minutes + 60 <= maxMinutes
                )
                ToadStepper(
                    value = stringResource(R.string.duration_minutes, limit.minutes % 60),
                    less = R.string.limit_minutes_less,
                    more = R.string.limit_minutes_more,
                    onLess = { step(-5) },
                    onMore = { step(5) },
                    lessEnabled = limit.minutes > LIMIT_MIN_MINUTES,
                    moreEnabled = limit.minutes < maxMinutes
                )
                Text(stringResource(R.string.limit_time_shared))
            }
            ToadCard {
                Text(
                    text = stringResource(R.string.limit_apps),
                    style = MaterialTheme.typography.titleMedium
                )
                if (apps == null) {
                    CircularProgressIndicator()
                } else {
                    apps.filter { it.packageName in limit.apps }.forEach { AppLabel(it) }
                }
                ToadSecondaryButton(stringResource(R.string.choose_apps), onClick = onChooseApps)
            }
            val problems = limitProblems(limit, apps?.map { it.packageName }?.toSet())
            problems.forEach { problem ->
                Text(
                    stringResource(
                        when (problem) {
                            LimitProblem.NoDays -> R.string.limit_problem_days
                            LimitProblem.NoApps -> R.string.limit_problem_apps
                        }
                    )
                )
            }
            ToadButton(
                stringResource(R.string.limit_save),
                onClick = onSave,
                enabled = problems.isEmpty()
            )
            if (!isNew && !locked) {
                ToadSecondaryButton(
                    stringResource(R.string.limit_delete),
                    onClick = { confirmingDelete = true }
                )
            }
        }
    }

    // Or a dialog hidden by the limit running out would open again by itself at midnight.
    LaunchedEffect(locked) { if (locked) confirmingDelete = false }

    if (confirmingDelete && !locked) {
        ToadConfirmDialog(
            title = stringResource(R.string.limit_delete_title),
            text = stringResource(R.string.limit_delete_text),
            confirm = stringResource(R.string.limit_delete_yes),
            dismiss = stringResource(R.string.limit_delete_no),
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
private fun EditLimitScreenPreview() {
    FocusToadTheme {
        EditLimitScreen(
            limit = DailyLimit(), apps = emptyList(), locked = false,
            maxMinutes = LIMIT_MAX_MINUTES, onChange = {}, onChooseApps = {}, onSave = {},
            onDelete = {}, onBack = {}
        )
    }
}
