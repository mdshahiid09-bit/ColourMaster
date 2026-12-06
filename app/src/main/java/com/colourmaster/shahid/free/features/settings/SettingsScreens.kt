package com.colourmaster.shahid.free.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.BuildConfig
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmConfirmDialog
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmSectionHeader
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.update.AppUpdateState
import androidx.compose.runtime.LaunchedEffect
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import kotlinx.coroutines.launch

private data class HubItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun GeneralSettingsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    // A. Game & Levels
    onOpenModes: () -> Unit,
    onOpenLevelMap: () -> Unit,
    onOpenDailyPuzzle: () -> Unit,
    onOpenProgression: () -> Unit,
    onOpenHistory: () -> Unit,
    // B. Rewards & Economy
    onOpenRewards: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenWallet: () -> Unit,
    // C. Personalization
    onOpenAppearance: () -> Unit,
    onOpenColorCustom: () -> Unit,
    onOpenTubeCustom: () -> Unit,
    onOpenBgCustom: () -> Unit,
    onOpenAvatar: () -> Unit,
    // D. Performance & Records
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    // E. General Settings
    onOpenAudio: () -> Unit,
    onOpenHaptics: () -> Unit,
    onOpenGameplay: () -> Unit,
    onOpenAnimations: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenData: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    val categories = listOf(
        "A. Game & Levels" to listOf(
            HubItem("Game Modes", "Classic, Mystery, Challenge, Time Attack & Daily", Icons.Rounded.SportsEsports, onOpenModes),
            HubItem("Level Map", "Browse 1000+ validated puzzle levels", Icons.Rounded.GridView, onOpenLevelMap),
            HubItem("Daily Puzzle", "Today's deterministic date-seeded challenge", Icons.Rounded.CalendarToday, onOpenDailyPuzzle),
            HubItem("Progression", "Tier progress from Beginner to Master", Icons.Rounded.AutoAwesome, onOpenProgression),
            HubItem("History", "Recent completed and failed runs", Icons.Rounded.History, onOpenHistory)
        ),
        "B. Rewards & Economy" to listOf(
            HubItem("Reward Center", "Daily login, weekly & milestone rewards", Icons.Rounded.CardGiftcard, onOpenRewards),
            HubItem("Shop & Boosters", "Buy boosters, themes & skins with coins", Icons.Rounded.ShoppingBag, onOpenShop),
            HubItem("Coins & Wallet", "Balance & full transaction history", Icons.Rounded.MonetizationOn, onOpenWallet)
        ),
        "C. Personalization" to listOf(
            HubItem("Theme Studio", "12 themes, custom studio & JSON import/export", Icons.Rounded.Brush, onOpenAppearance),
            HubItem("Ball Colour Customization", "Edit individual ball colours & palettes", Icons.Rounded.ColorLens, onOpenColorCustom),
            HubItem("Tube Customization", "Choose from 6 glass tube designs", Icons.Rounded.Science, onOpenTubeCustom),
            HubItem("Background Customization", "Customize board gradient backgrounds", Icons.Rounded.Gradient, onOpenBgCustom),
            HubItem("Avatar & Profile", "Customize your player name & emblem", Icons.Rounded.Face, onOpenAvatar)
        ),
        "D. Performance & Records" to listOf(
            HubItem("Achievements", "Track & claim milestone rewards", Icons.Rounded.EmojiEvents, onOpenAchievements),
            HubItem("Statistics", "Moves, playtime, coins, hints & win streaks", Icons.Rounded.BarChart, onOpenStats),
            HubItem("Streaks", "Consecutive daily activity & streak history", Icons.Rounded.LocalFireDepartment, onOpenStreaks),
            HubItem("Local Records", "Offline personal bests on this device", Icons.Rounded.Leaderboard, onOpenLeaderboard)
        ),
        "E. General Settings" to listOf(
            HubItem("Sound & Music", "Effects, ambient music & volume sliders", Icons.Rounded.VolumeUp, onOpenAudio),
            HubItem("Haptic Settings", "Vibration intensity & distinct pulses", Icons.Rounded.Vibration, onOpenHaptics),
            HubItem("Gameplay Controls", "Tap, drag, left-handed & HUD options", Icons.Rounded.SportsEsports, onOpenGameplay),
            HubItem("Animation Settings", "Speed, intensity & ambient FX", Icons.Rounded.Animation, onOpenAnimations),
            HubItem("Accessibility & Reduced Motion", "High contrast, larger text & colour-blind mode", Icons.Rounded.AccessibilityNew, onOpenAccessibility),
            HubItem("Language", "App display language", Icons.Rounded.Language, onOpenLanguage),
            HubItem("Data & Reset Game Data", "Export, import & reset progress", Icons.Rounded.Storage, onOpenData),
            HubItem("Privacy Policy", "Offline-first data guarantee", Icons.Rounded.PrivacyTip, onOpenPrivacy),
            HubItem("Help & Support", "Rules, FAQ & interactive tutorial", Icons.Rounded.Help, onOpenHelp),
            HubItem("About Colour Master", "Version, package ID & architecture", Icons.Rounded.Info, onOpenAbout)
        )
    )

    Scaffold(
        topBar = { CmTopBar(title = "Settings & Game Hub", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CmGlassCard {
                    ToggleRow("Confirm Restart", "Ask before resetting a level", settings.confirmRestart) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(confirmRestart = v) } }
                    }
                    Spacer(Modifier.height(4.dp))
                    ToggleRow("Confirm Exit", "Ask before leaving an active level", settings.confirmExit) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(confirmExit = v) } }
                    }
                }

                categories.forEach { (categoryTitle, items) ->
                    CmSectionHeader(title = categoryTitle)
                    items.forEach { item ->
                        CmGlassCard(onClick = item.onClick) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(item.icon, contentDescription = null, tint = Color(tokens.primaryColor))
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                    Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Audio Settings", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CmGlassCard {
                    ToggleRow("Background Music", "Ambient puzzle audio", settings.musicEnabled) { v ->
                        container.soundManager.playToggle()
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(musicEnabled = v) } }
                    }
                    Text("Music Volume: ${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                    Slider(value = settings.musicVolume, onValueChange = { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(musicVolume = v) } }
                    })
                }
                CmGlassCard {
                    ToggleRow("Sound Effects", "Confetti, ball drop, star chimes & UI sounds", settings.soundEffectsEnabled) { v ->
                        scope.launch {
                            container.settingsDataStore.updateSettings { it.copy(soundEffectsEnabled = v) }
                            if (v) container.soundManager.playToggle()
                        }
                    }
                    Text("Effects Volume: ${(settings.effectsVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                    Slider(value = settings.effectsVolume, onValueChange = { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(effectsVolume = v) } }
                    })
                }
            }
        }
    }
}

@Composable
fun HapticSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Haptic Settings", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CmGlassCard {
                    ToggleRow("Vibration Enabled", "Tactile feedback during gameplay", settings.vibrationEnabled) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(vibrationEnabled = v) } }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Haptic Intensity: ${(settings.hapticIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                    Slider(value = settings.hapticIntensity, onValueChange = { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(hapticIntensity = v) } }
                    })
                }
                CmGlassCard {
                    ToggleRow("Distinct Success & Error Pulses", "Double pulse on invalid moves", settings.distinctSuccessErrorHaptics) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(distinctSuccessErrorHaptics = v) } }
                    }
                }
            }
        }
    }
}

@Composable
fun GameplaySettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Gameplay Settings", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CmGlassCard {
                    ToggleRow("Tap-to-Move", "Tap source tube then destination tube", settings.tapToMoveEnabled) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(tapToMoveEnabled = v) } }
                    }
                    ToggleRow("Drag-and-Drop", "Drag top ball directly onto a destination tube", settings.dragAndDropEnabled) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(dragAndDropEnabled = v) } }
                    }
                    ToggleRow("Left-Handed Booster Bar", "Mirror booster bar order for left-handed play", settings.leftHandedMode) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(leftHandedMode = v) } }
                    }
                    ToggleRow("Show Valid Destinations", "Glow tubes that can accept the selected ball", settings.showValidDestinations) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(showValidDestinations = v) } }
                    }
                    ToggleRow("Auto-Select Matching Tube", "Move automatically when only 1 matching tube exists", settings.autoSelectMatchingDestination) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(autoSelectMatchingDestination = v) } }
                    }
                    ToggleRow("Show Move Counter", "Display moves in gameplay HUD", settings.showMoveCounter) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(showMoveCounter = v) } }
                    }
                    ToggleRow("Show Timer", "Display timer in gameplay HUD", settings.showTimer) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(showTimer = v) } }
                    }
                    ToggleRow("Undo Confirmation", "Ask before spending an Undo booster", settings.undoConfirmation) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(undoConfirmation = v) } }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()
    val languages = listOf("en" to "English (Default)", "hi" to "हिन्दी (Hindi)", "es" to "Español", "fr" to "Français")

    Scaffold(
        topBar = { CmTopBar(title = "Language Settings", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                languages.forEach { (code, name) ->
                    CmGlassCard(onClick = {
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(languageCode = code) } }
                    }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            RadioButton(selected = settings.languageCode == code, onClick = {
                                scope.launch { container.settingsDataStore.updateSettings { it.copy(languageCode = code) } }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccessibilitySettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Accessibility", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CmGlassCard {
                    ToggleRow("High Contrast Mode", "Maximize background and border contrast", settings.highContrast) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(highContrast = v) } }
                    }
                    ToggleRow("Larger Text", "Increase typography scale by 15%", settings.largerText) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(largerText = v) } }
                    }
                    ToggleRow("Reduced Motion", "Disable shake & confetti animations", settings.reducedMotion) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(reducedMotion = v) } }
                    }
                    ToggleRow("Alternative Ball Symbols", "Draw distinct geometric symbols on every ball", settings.ballPatternsEnabled) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(ballPatternsEnabled = v) } }
                    }
                    ToggleRow("Colour-Blind Friendly Palette", "Use Okabe-Ito high-distinction ball palette", settings.colorBlindPalette) { v ->
                        scope.launch { container.settingsDataStore.updateSettings { it.copy(colorBlindPalette = v) } }
                    }
                }
            }
        }
    }
}

@Composable
fun DataManagementScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var confirmAction by remember { mutableStateOf<String?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    Scaffold(
        topBar = { CmTopBar(title = "Data & Progress", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CmPrimaryButton("Export Settings JSON", onClick = {
                    scope.launch {
                        val json = container.settingsDataStore.exportJson()
                        clipboard.setText(AnnotatedString(json))
                        snackbar.showSnackbar("Settings JSON copied to clipboard")
                    }
                }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Import Settings JSON", onClick = { showImportDialog = true }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Reset Settings", onClick = { confirmAction = "reset_settings" }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Clear Custom Themes", onClick = { confirmAction = "clear_themes" }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Show Onboarding Again", onClick = { confirmAction = "show_onboarding" }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Reset All Game Progress", onClick = { confirmAction = "reset_progress" }, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    when (confirmAction) {
        "reset_settings" -> CmConfirmDialog(
            title = "Reset Settings?",
            message = "All audio, haptic, gameplay, and accessibility preferences will return to defaults.",
            isDestructive = true,
            onConfirm = {
                confirmAction = null
                scope.launch {
                    container.settingsDataStore.resetSettings()
                    snackbar.showSnackbar("Settings reset to defaults")
                }
            },
            onDismiss = { confirmAction = null }
        )
        "clear_themes" -> CmConfirmDialog(
            title = "Clear Custom Themes?",
            message = "All saved custom themes will be permanently deleted.",
            isDestructive = true,
            onConfirm = {
                confirmAction = null
                scope.launch {
                    container.themeRepository.clearCustomThemes()
                    snackbar.showSnackbar("Custom themes cleared")
                }
            },
            onDismiss = { confirmAction = null }
        )
        "show_onboarding" -> CmConfirmDialog(
            title = "Show Onboarding Again?",
            message = "The welcome introduction will be shown on your next app launch. Your levels, coins, and stats will not be deleted.",
            confirmText = "Reset Onboarding",
            onConfirm = {
                confirmAction = null
                scope.launch {
                    container.settingsDataStore.resetOnboardingForReplay()
                    snackbar.showSnackbar("Onboarding will appear on next launch")
                }
            },
            onDismiss = { confirmAction = null }
        )
        "reset_progress" -> CmConfirmDialog(
            title = "Reset All Game Progress?",
            message = "This permanently deletes level completions, stars, coins, achievements, and game history.",
            isDestructive = true,
            onConfirm = {
                confirmAction = null
                scope.launch {
                    container.gameRepository.resetGameProgress()
                    snackbar.showSnackbar("Game progress reset")
                }
            },
            onDismiss = { confirmAction = null }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = Color(tokens.dialogColor),
            title = { Text("Import Settings JSON", color = Color(tokens.textColor)) },
            text = {
                OutlinedTextField(value = importText, onValueChange = { importText = it }, minLines = 4, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                CmPrimaryButton("Import", onClick = {
                    scope.launch {
                        val res = container.settingsDataStore.importJson(importText)
                        showImportDialog = false
                        snackbar.showSnackbar(res.fold({ "Settings imported!" }, { "Invalid JSON: ${it.message}" }))
                    }
                })
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "Privacy Policy", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                CmGlassCard {
                    Text("Offline-First Privacy Guarantee", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Colour Master stores all gameplay progress, statistics, custom themes, and settings exclusively on your device using Android Room and DataStore.\n\n" +
                            "• No personal data is collected, transmitted, or sold.\n" +
                            "• No analytics SDKs or third-party ad trackers are active.\n" +
                            "• You can export or delete your local data anytime from Data & Progress Management.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(onBack: () -> Unit, onOpenTutorial: () -> Unit) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "Help & Support", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CmGlassCard {
                    Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Q: Are all 1000+ levels solvable?\nYes! Every generated level is verified by the built-in BallSortSolver before it is presented.\n\n" +
                            "Q: How does Safe Shuffle work?\nSafe Shuffle only rearranges unsolved balls into a solver-verified solvable state.\n\n" +
                            "Q: Will I lose my progress if I close the app?\nNo. Your active board is auto-saved after every valid move.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
                CmPrimaryButton("Open Interactive Tutorial", onClick = onOpenTutorial, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun AboutScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val updateState by container.updateManager.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(updateState) {
        when (val st = updateState) {
            is AppUpdateState.UpToDate -> {
                snackbar.showSnackbar("You are on the latest version (v${BuildConfig.VERSION_NAME}).")
                container.updateManager.dismissNonForcedState()
            }
            is AppUpdateState.Error -> if (st.release == null) {
                snackbar.showSnackbar(st.message)
                container.updateManager.dismissNonForcedState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = { CmTopBar(title = "About Colour Master", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CmGlassCard {
                    Text("Colour Master — Ball Sort Puzzle", style = MaterialTheme.typography.headlineSmall, color = Color(tokens.textColor))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                            "Package: ${BuildConfig.APPLICATION_ID}\n" +
                            "Stack: Kotlin • Jetpack Compose • Material 3 • Room • DataStore\n" +
                            "Architecture: Pure Kotlin Game Engine + MVVM",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
                CmPrimaryButton(
                    text = if (updateState is AppUpdateState.Checking) "Checking GitHub Releases..." else "Check for Updates",
                    enabled = updateState !is AppUpdateState.Checking,
                    onClick = {
                        container.soundManager.playButton()
                        container.updateManager.checkForUpdates(manual = true)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                CmSecondaryButton("View Permissions Explanation", onClick = onOpenPermissions, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalThemeTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color(tokens.textColor))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
