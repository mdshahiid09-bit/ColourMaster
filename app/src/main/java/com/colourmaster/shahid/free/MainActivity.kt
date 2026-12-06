package com.colourmaster.shahid.free

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.colourmaster.shahid.free.core.designsystem.ColourMasterTheme
import com.colourmaster.shahid.free.core.navigation.AppNavHost
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.features.customization.PredefinedThemes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ColourMasterApp).container

        setContent {
            val activeTheme by container.themeRepository.observeActiveTheme()
                .collectAsState(initial = PredefinedThemes.all.first())
            val settings by container.settingsDataStore.settingsFlow
                .collectAsState(initial = AppSettings())

            ColourMasterTheme(tokens = activeTheme, settings = settings) {
                AppNavHost(container = container, settings = settings)
            }
        }
    }
}
