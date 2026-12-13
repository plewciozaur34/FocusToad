package com.plewciozaur34.focustoad.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.plewciozaur34.focustoad.R
import com.plewciozaur34.focustoad.ui.components.ToadCard

@Composable
fun ScheduleScreen(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    TabScreen(R.string.tab_schedule, onOpenSettings, modifier) {
        ToadCard {
            Text(stringResource(R.string.schedule_empty))
        }
    }
}
