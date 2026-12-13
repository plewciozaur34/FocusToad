package com.plewciozaur34.focustoad.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.apps.InstalledApp
import com.plewciozaur34.focustoad.blocking.EmergencyBreak
import com.plewciozaur34.focustoad.blocking.ResetRequest
import com.plewciozaur34.focustoad.nfc.NfcAvailability
import com.plewciozaur34.focustoad.nfc.RegisterResult
import com.plewciozaur34.focustoad.nfc.TagUiState
import com.plewciozaur34.focustoad.nfc.canRegisterTag
import com.plewciozaur34.focustoad.permissions.PermissionStep
import com.plewciozaur34.focustoad.ui.components.ToadButton
import com.plewciozaur34.focustoad.ui.components.ToadCard
import com.plewciozaur34.focustoad.ui.components.ToadSecondaryButton

/** Whether a tag is registered, and the button to register one. */
@Composable
private fun TagCard(
    nfcOn: Boolean,
    tag: TagUiState,
    onRegister: () -> Unit,
    onCancel: () -> Unit
) {
    ToadCard {
        Text(
            text = stringResource(R.string.tag_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            stringResource(if (tag.registered) R.string.tag_registered else R.string.tag_none)
        )
        when {
            tag.availability == NfcAvailability.Missing ->
                Text(stringResource(R.string.tag_nfc_missing))
            tag.availability == NfcAvailability.Off ->
                Text(stringResource(R.string.tag_nfc_off))
            tag.scanning -> {
                Text(stringResource(R.string.tag_hold))
                CircularProgressIndicator()
                ToadSecondaryButton(stringResource(R.string.tag_cancel), onClick = onCancel)
            }
            else -> {
                val canRegister = canRegisterTag(hasTag = tag.registered, nfcOn = nfcOn)
                tag.result?.let { Text(stringResource(it.message())) }
                ToadButton(
                    stringResource(if (tag.registered) R.string.tag_replace else R.string.tag_register),
                    onClick = onRegister,
                    enabled = canRegister
                )
                if (!canRegister) Text(stringResource(R.string.tag_replace_locked))
            }
        }
    }
}

/** Lists what has been switched off or never allowed, with a button to set up each one. */
@Composable
private fun MissingPermissionsCard(
    missing: List<PermissionStep>,
    onSetUp: (PermissionStep) -> Unit
) {
    ToadCard {
        Text(
            text = stringResource(R.string.permissions_missing_title),
            style = MaterialTheme.typography.titleMedium
        )
        missing.forEach { step ->
            ToadSecondaryButton(
                stringResource(R.string.permissions_missing_set_up, stringResource(step.title())),
                onClick = { onSetUp(step) }
            )
        }
    }
}

@StringRes
private fun RegisterResult.message(): Int = when (this) {
    RegisterResult.Success -> R.string.tag_result_success
    RegisterResult.BlockedWhileOn -> R.string.tag_replace_locked
    RegisterResult.NotWritable -> R.string.tag_result_not_writable
    RegisterResult.TooSmall -> R.string.tag_result_too_small
    RegisterResult.Unsupported -> R.string.tag_result_unsupported
    RegisterResult.Failed -> R.string.tag_result_failed
}

/** [apps] is every app on the phone, or null while the list is still loading. */
@Composable
fun NfcScreen(
    apps: List<InstalledApp>?,
    chosen: Set<String>,
    nfcOn: Boolean,
    // Whether anything is blocked, by the tag or by the schedule.
    blockActive: Boolean,
    onNfcOnChange: (Boolean) -> Unit,
    tag: TagUiState,
    onRegisterTag: () -> Unit,
    onCancelRegisterTag: () -> Unit,
    lastBreak: EmergencyBreak?,
    breakMinutes: Int,
    onStartBreak: () -> Unit,
    onEndBreak: () -> Unit,
    resetRequest: ResetRequest?,
    onChooseApps: () -> Unit,
    missing: List<PermissionStep>,
    onSetUp: (PermissionStep) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    TabScreen(R.string.tab_nfc, onOpenSettings, modifier) {
        if (missing.isNotEmpty()) MissingPermissionsCard(missing, onSetUp)
        ToadCard {
            Text(
                text = stringResource(if (nfcOn) R.string.nfc_status_on else R.string.nfc_status_off),
                style = MaterialTheme.typography.titleMedium
            )
            // Only the tag turns blocking off.
            if (nfcOn) {
                Text(stringResource(R.string.nfc_off_with_tag))
                resetRequest?.let { ResetCountdown(it) }
            } else {
                ToadButton(
                    stringResource(R.string.nfc_turn_on),
                    onClick = { onNfcOnChange(true) }
                )
            }
        }
        BreakCard(
            lastBreak = lastBreak,
            blockActive = blockActive,
            minutes = breakMinutes,
            onStart = onStartBreak,
            onEnd = onEndBreak
        )
        TagCard(nfcOn, tag, onRegisterTag, onCancelRegisterTag)
        ToadCard {
            Text(
                text = stringResource(R.string.nfc_apps_title),
                style = MaterialTheme.typography.titleMedium
            )
            // A chosen app that has since been uninstalled is not in the list, so it isn't shown.
            val chosenApps = apps?.filter { it.packageName in chosen }
            when {
                chosen.isEmpty() -> Text(stringResource(R.string.nfc_empty))
                chosenApps == null -> CircularProgressIndicator()
                chosenApps.isEmpty() -> Text(stringResource(R.string.nfc_empty))
                else -> chosenApps.forEach { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AppLabel(app)
                    }
                }
            }
            ToadButton(stringResource(R.string.choose_apps), onClick = onChooseApps)
        }
    }
}
