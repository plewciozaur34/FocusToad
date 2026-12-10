package com.plewciozaur34.focustoad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.plewciozaur34.focustoad.ui.ThemeDemoScreen
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Temporary switch, until day and night follow the times in settings.
            var isNight by rememberSaveable { mutableStateOf(false) }
            FocusToadTheme(isNight = isNight) {
                ThemeDemoScreen(isNight = isNight, onToggleNight = { isNight = !isNight })
            }
        }
    }
}
