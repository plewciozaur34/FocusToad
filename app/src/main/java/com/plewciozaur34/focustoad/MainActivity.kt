package com.plewciozaur34.focustoad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.ui.MainScreen
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val nfcAppsStore = NfcAppsStore(this)
        setContent {
            // null until the saved choice has been read.
            val nfcApps by nfcAppsStore.apps.collectAsState(initial = null)
            // Temporary switch, until day and night follow the times in settings.
            var isNight by rememberSaveable { mutableStateOf(false) }
            FocusToadTheme(isNight = isNight) {
                // Waiting avoids showing, and then saving over, an empty choice.
                nfcApps?.let { apps ->
                    MainScreen(
                        nfcApps = apps,
                        onNfcAppChange = { packageName, blocked ->
                            lifecycleScope.launch { nfcAppsStore.setBlocked(packageName, blocked) }
                        },
                        isNight = isNight,
                        onToggleNight = { isNight = !isNight }
                    )
                }
            }
        }
    }
}
