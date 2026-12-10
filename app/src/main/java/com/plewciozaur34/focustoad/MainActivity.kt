package com.plewciozaur34.focustoad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.plewciozaur34.focustoad.apps.NfcAppsStore
import com.plewciozaur34.focustoad.ui.MainScreen
import com.plewciozaur34.focustoad.ui.theme.FocusToadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val nfcAppsStore = NfcAppsStore(this)
        setContent {
            var nfcApps by remember { mutableStateOf(nfcAppsStore.load()) }
            // Temporary switch, until day and night follow the times in settings.
            var isNight by rememberSaveable { mutableStateOf(false) }
            FocusToadTheme(isNight = isNight) {
                MainScreen(
                    nfcApps = nfcApps,
                    onNfcAppsChange = {
                        nfcApps = it
                        nfcAppsStore.save(it)
                    },
                    isNight = isNight,
                    onToggleNight = { isNight = !isNight }
                )
            }
        }
    }
}
