package com.plewciozaur34.focustoad.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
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
import com.plewciozaur34.focustoad.permissions.PermissionStep
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

/**
 * Goes through [steps] one full screen at a time. [missing] is what is still not allowed right now,
 * so a step shows as done once you come back from the phone's settings.
 * [canClose] lets the back gesture leave from the first step.
 */
@Composable
fun PermissionWalkthrough(
    steps: List<PermissionStep>,
    missing: List<PermissionStep>,
    canClose: Boolean,
    onAllow: (PermissionStep) -> Unit,
    onFinish: () -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(steps.indices)]
    val next: () -> Unit = { if (index < steps.lastIndex) index++ else onFinish() }

    // Back returns to the step before.
    BackHandler(enabled = index > 0 || canClose) {
        if (index > 0) index-- else onFinish()
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (steps.size > 1) {
                Text(stringResource(R.string.walkthrough_progress, index + 1, steps.size))
            }
            Text(
                text = stringResource(step.title()),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            ToadCard {
                Text(stringResource(step.reason()))
                if (step in missing) {
                    Text(stringResource(step.howTo()))
                } else {
                    Text(
                        text = stringResource(R.string.walkthrough_granted),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            if (step in missing) {
                ToadButton(stringResource(step.action()), onClick = { onAllow(step) })
                ToadSecondaryButton(stringResource(R.string.walkthrough_skip), onClick = next)
            } else {
                ToadButton(
                    stringResource(
                        if (index < steps.lastIndex) R.string.walkthrough_next
                        else R.string.walkthrough_done
                    ),
                    onClick = next
                )
            }
        }
    }
}

/** Why FocusToad needs it. */
@StringRes
private fun PermissionStep.reason(): Int = when (this) {
    PermissionStep.Accessibility -> R.string.permission_accessibility_reason
    PermissionStep.UsageAccess -> R.string.permission_usage_reason
    PermissionStep.Notifications -> R.string.permission_notifications_reason
    PermissionStep.Nfc -> R.string.permission_nfc_reason
}

/** What to do after pressing the button. */
@StringRes
private fun PermissionStep.howTo(): Int = when (this) {
    PermissionStep.Accessibility -> R.string.permission_accessibility_how
    PermissionStep.UsageAccess -> R.string.permission_usage_how
    PermissionStep.Notifications -> R.string.permission_notifications_how
    PermissionStep.Nfc -> R.string.permission_nfc_how
}

@StringRes
private fun PermissionStep.action(): Int =
    if (this == PermissionStep.Notifications) R.string.walkthrough_allow
    else R.string.walkthrough_open_settings

@Preview
@Composable
private fun PermissionWalkthroughPreview() {
    FocusToadTheme(isNight = false) {
        PermissionWalkthrough(
            steps = PermissionStep.entries, missing = PermissionStep.entries,
            canClose = false, onAllow = {}, onFinish = {}
        )
    }
}
