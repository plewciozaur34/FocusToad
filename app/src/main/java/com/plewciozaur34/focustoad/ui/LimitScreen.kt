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
import com.plewciozaur34.focustoad.blocking.limitAppliesOn
import com.plewciozaur34.focustoad.blocking.usedMinutes
import com.plewciozaur34.focustoad.limit.DailyLimit
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.components.ToadSwitch
import com.plewciozaur34.focustoad.ui.components.ToadUsageBar
import java.time.DayOfWeek

/**
 * The list of daily limits. [apps] is null while the phone's apps are still loading. Limits in
 * [lockedIds] have run out today, so they cannot be switched off. [usedMsByApp] is how long each app
 * has been used today, or null while it is being read. Without [usageAccess] it cannot be read.
 */
@Composable
fun LimitScreen(
    limits: List<DailyLimit>,
    apps: List<InstalledApp>?,
    lockedIds: Set<Int>,
    today: DayOfWeek,
    usedMsByApp: Map<String, Long>?,
    usageAccess: Boolean,
    onAdd: () -> Unit,
    onEdit: (DailyLimit) -> Unit,
    onEnabledChange: (id: Int, enabled: Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabScreen(R.string.tab_limit, onOpenSettings, modifier) {
        if (limits.isEmpty()) {
            ToadCard {
                Text(stringResource(R.string.limit_empty))
            }
        }
        limits.forEach { limit ->
            LimitCard(
                limit = limit,
                apps = apps,
                locked = limit.id in lockedIds,
                today = today,
                usedMsByApp = usedMsByApp,
                usageAccess = usageAccess,
                onEdit = { onEdit(limit) },
                onEnabledChange = { onEnabledChange(limit.id, it) }
            )
        }
        ToadButton(stringResource(R.string.limit_add), onClick = onAdd)
    }
}

@Composable
private fun LimitCard(
    limit: DailyLimit,
    apps: List<InstalledApp>?,
    locked: Boolean,
    today: DayOfWeek,
    usedMsByApp: Map<String, Long>?,
    usageAccess: Boolean,
    onEdit: () -> Unit,
    onEnabledChange: (Boolean) -> Unit
) {
    // An app that has since been uninstalled is not in the list, so it isn't shown.
    val names = apps?.filter { it.packageName in limit.apps }?.joinToString { it.name }
    val appsText = names?.ifEmpty { stringResource(R.string.limit_no_apps) }.orEmpty()
    // A limit without a name is known by its apps.
    val title = limit.name.ifEmpty { appsText }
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
                checked = limit.enabled,
                onCheckedChange = onEnabledChange,
                description = stringResource(R.string.limit_switch, title),
                // Switching a limit off would end its block.
                enabled = !locked
            )
        }
        if (limit.name.isNotEmpty() && apps != null) Text(appsText)
        Text(daysText(limit.days))
        Text(stringResource(R.string.limit_per_day, durationText(limit.minutes)))
        when {
            !limit.enabled -> Text(stringResource(R.string.limit_off))
            !limitAppliesOn(limit, today) -> Text(stringResource(R.string.limit_not_today))
            !usageAccess -> Text(stringResource(R.string.limit_no_usage_access))
            usedMsByApp != null -> {
                val used = usedMinutes(limit, usedMsByApp)
                Text(
                    stringResource(
                        R.string.limit_used,
                        durationText(used),
                        durationText(limit.minutes)
                    )
                )
                ToadUsageBar(used = used, total = limit.minutes)
            }
        }
        ToadSecondaryButton(stringResource(R.string.limit_edit), onClick = onEdit)
    }
}
