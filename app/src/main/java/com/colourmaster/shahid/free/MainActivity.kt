package com.colourmaster.shahid.free

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.colourmaster.shahid.free.core.designsystem.ColourMasterTheme
import com.colourmaster.shahid.free.core.navigation.AppNavHost
import com.colourmaster.shahid.free.core.update.AppUpdateState
import com.colourmaster.shahid.free.features.customization.PredefinedThemes
import com.colourmaster.shahid.free.features.update.ForcedUpdateScreen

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
            val updateState by container.updateManager.state.collectAsState()

            LaunchedEffect(Unit) {
                container.updateManager.checkOnAppLaunch()
            }

            val loadedSettings = settings
            if (loadedSettings == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(activeTheme.backgroundColor))
                )
            } else {
                val isForcedUpdateVisible = updateState is AppUpdateState.Available ||
                    updateState is AppUpdateState.Downloading ||
                    updateState is AppUpdateState.Downloaded ||
                    (updateState is AppUpdateState.Error && (updateState as AppUpdateState.Error).release != null)

                ColourMasterTheme(tokens = activeTheme, settings = loadedSettings) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavHost(container = container, settings = loadedSettings)

                        AnimatedVisibility(
                            visible = isForcedUpdateVisible,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            ForcedUpdateScreen(
                                container = container,
                                updateState = updateState
                            )
                        }
                    }
                }
            }
        }
    }
}
