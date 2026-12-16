package com.plewciozaur34.focustoad.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.blocking.isPeriodActive
import com.plewciozaur34.focustoad.schedule.SchedulePeriod
import com.plewciozaur34.focustoad.ui.components.ToadBadge
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadSwitch
import java.time.LocalDateTime

/** The list of schedule periods. [apps] is null while the phone's apps are still loading. */
@Composable
fun ScheduleScreen(
    periods: List<SchedulePeriod>,
    apps: List<InstalledApp>?,
    now: LocalDateTime,
    onAdd: () -> Unit,
    onEdit: (SchedulePeriod) -> Unit,
    onEnabledChange: (id: Int, enabled: Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabScreen(R.string.tab_schedule, onOpenSettings, modifier) {
        if (periods.isEmpty()) {
            ToadCard {
                Text(stringResource(R.string.schedule_empty))
            }
        }
        periods.forEach { period ->
            PeriodCard(
                period = period,
                apps = apps,
                blocking = isPeriodActive(period, now),
                onEdit = { onEdit(period) },
                onEnabledChange = { onEnabledChange(period.id, it) }
            )
        }
        ToadButton(stringResource(R.string.schedule_add), onClick = onAdd)
    }
}

@Composable
private fun PeriodCard(
    period: SchedulePeriod,
    apps: List<InstalledApp>?,
    blocking: Boolean,
    onEdit: () -> Unit,
    onEnabledChange: (Boolean) -> Unit
) {
    val days = daysText(period.days)
    val times = stringResource(
        if (period.isOvernight) R.string.schedule_times_overnight else R.string.schedule_times,
        timeText(period.startMinutes),
        timeText(period.endMinutes)
    )
    // A period without a name is known by its days.
    val title = period.name.ifEmpty { days }
    ToadCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            ToadSwitch(
                checked = period.enabled,
                onCheckedChange = onEnabledChange,
                description = stringResource(R.string.schedule_switch, title),
                // Switching a period off would end its block.
                enabled = !blocking
            )
        }
        if (period.name.isNotEmpty()) Text(days)
        Text(times)
        if (apps != null) {
            // An app that has since been uninstalled is not in the list, so it isn't shown.
            val names = apps.filter { it.packageName in period.apps }.joinToString { it.name }
            Text(names.ifEmpty { stringResource(R.string.schedule_no_apps) })
        }
        if (!period.enabled) Text(stringResource(R.string.schedule_off))
        if (blocking) ToadBadge(stringResource(R.string.schedule_blocking))
        ToadSecondaryButton(stringResource(R.string.schedule_edit), onClick = onEdit)
    }
}
