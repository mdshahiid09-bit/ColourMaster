package com.colourmaster.shahid.free

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.colourmaster.shahid.free.core.designsystem.ColourMasterTheme
import com.colourmaster.shahid.free.core.navigation.AppNavHost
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
                .collectAsState(initial = null)

            val loadedSettings = settings
            if (loadedSettings == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(activeTheme.backgroundColor))
                )
            } else {
                ColourMasterTheme(tokens = activeTheme, settings = loadedSettings) {
                    AppNavHost(container = container, settings = loadedSettings)
                }
            }
        }
    }
}
