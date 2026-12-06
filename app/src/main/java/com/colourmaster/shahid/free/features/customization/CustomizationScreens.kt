package com.colourmaster.shahid.free.features.customization

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.common.ColorUtils
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmConfirmDialog
import com.colourmaster.shahid.free.core.designsystem.components.CmEmptyState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.TubeState
import com.colourmaster.shahid.free.game.ui.BallGraphic
import com.colourmaster.shahid.free.game.ui.TubeItem
import kotlinx.coroutines.launch

@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenColorCustom: () -> Unit,
    onOpenBallSkins: () -> Unit,
    onOpenTubeSkins: () -> Unit,
    onOpenBackgrounds: () -> Unit,
    onOpenAnimations: () -> Unit,
    onOpenThemeCollection: () -> Unit,
    onOpenCustomThemes: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val items = listOf(
        Triple("Custom Theme Studio", "Full live theme builder with HEX/RGB/HSL & JSON", Icons.Rounded.Brush to onOpenStudio),
        Triple("Theme Collection", "Browse & preview 12 built-in themes", Icons.Rounded.Palette to onOpenThemeCollection),
        Triple("Ball Skins", "8 finishes: Glossy, Matte, Neon, Crystal & more", Icons.Rounded.SportsBaseball to onOpenBallSkins),
        Triple("Tube Skins", "6 glass styles: Classic, Frosted, Neon & more", Icons.Rounded.Science to onOpenTubeSkins),
        Triple("Ball & UI Colours", "Customize individual ball and accent colours", Icons.Rounded.ColorLens to onOpenColorCustom),
        Triple("Board Backgrounds", "Customize board gradient start & end colours", Icons.Rounded.Gradient to onOpenBackgrounds),
        Triple("Animation Settings", "Speed, particles & reduced-motion controls", Icons.Rounded.Animation to onOpenAnimations),
        Triple("Manage Custom Themes", "Rename, export, import or delete saved themes", Icons.Rounded.Edit to onOpenCustomThemes)
    )

    Scaffold(
        topBar = { CmTopBar(title = "Appearance & Studio", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items.forEach { (title, subtitle, iconAndClick) ->
                    CmGlassCard(onClick = iconAndClick.second) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(iconAndClick.first, contentDescription = null, tint = Color(tokens.primaryColor))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomThemeStudioScreen(
    container: AppContainer,
    editThemeId: String?,
    onBack: () -> Unit
) {
    val activeTokens = LocalThemeTokens.current
    val customThemes by container.themeRepository.observeCustomThemes().collectAsState(initial = emptyList())
    val base = remember(editThemeId, customThemes, activeTokens) {
        customThemes.firstOrNull { it.id == editThemeId } ?: activeTokens
    }

    var draft by remember(base) {
        mutableStateOf(
            base.copy(
                id = if (editThemeId != null && customThemes.any { it.id == editThemeId }) editThemeId else "",
                name = if (editThemeId != null && customThemes.any { it.id == editThemeId }) base.name else "${base.name} Custom"
            )
        )
    }
    var pickingTarget by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var pickingKey by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    val properties = listOf(
        "primary" to ("Primary Colour" to draft.primaryColor),
        "secondary" to ("Secondary Colour" to draft.secondaryColor),
        "accent" to ("Accent Colour" to draft.accentColor),
        "background" to ("Background Colour" to draft.backgroundColor),
        "surface" to ("Surface Colour" to draft.surfaceColor),
        "card" to ("Card Colour" to draft.cardColor),
        "button" to ("Button Colour" to draft.buttonColor),
        "text" to ("Text Colour" to draft.textColor),
        "progress" to ("Progress Indicator" to draft.progressIndicatorColor),
        "navigation" to ("Navigation Colour" to draft.navigationColor),
        "dialog" to ("Dialog Colour" to draft.dialogColor),
        "boardStart" to ("Board Gradient Start" to draft.boardBackgroundStart),
        "boardEnd" to ("Board Gradient End" to draft.boardBackgroundEnd),
        "tubeGlass" to ("Tube Glass Colour" to draft.tubeGlassColor),
        "tubeBorder" to ("Tube Border Colour" to draft.tubeBorderColor),
        "tubeHighlight" to ("Tube Highlight" to draft.tubeHighlightColor),
        "selection" to ("Selection Indicator" to draft.selectionIndicatorColor),
        "emptyTube" to ("Empty Tube Colour" to draft.emptyTubeColor)
    )

    Scaffold(
        topBar = { CmTopBar(title = "Custom Theme Studio", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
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
                // Live Preview Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(draft.cardColor),
                    border = BorderStroke(1.5.dp, Color(draft.primaryColor))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(draft.boardBackgroundStart), Color(draft.boardBackgroundEnd))
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Live Preview: ${draft.name}", style = MaterialTheme.typography.titleMedium, color = Color(draft.textColor))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            draft.ballColors.take(6).forEachIndexed { idx, col ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(col))
                                        .clickable {
                                            pickingKey = "ball_$idx"
                                            pickingTarget = "Ball #${idx + 1}" to col
                                        }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = Color(draft.buttonColor), shape = RoundedCornerShape(12.dp)) {
                                Text("Sample Button", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = ColorUtils.contrastTextOn(draft.buttonColor))
                            }
                            Surface(color = Color(draft.surfaceColor), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(draft.tubeBorderColor))) {
                                Text("Tube Border", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(draft.textColor))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it) },
                    label = { Text("Theme Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Dark Mode Theme", style = MaterialTheme.typography.bodyLarge, color = Color(activeTokens.textColor))
                    Switch(checked = draft.isDark, onCheckedChange = { draft = draft.copy(isDark = it) })
                }

                properties.forEach { (key, labelAndColor) ->
                    val (label, colorVal) = labelAndColor
                    CmGlassCard(onClick = {
                        pickingKey = key
                        pickingTarget = label to colorVal
                    }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(label, style = MaterialTheme.typography.titleSmall, color = Color(activeTokens.textColor))
                                Text(ColorUtils.formatHex(colorVal, true), style = MaterialTheme.typography.labelSmall, color = Color(activeTokens.textColor).copy(alpha = 0.65f))
                            }
                            Surface(
                                modifier = Modifier.size(30.dp),
                                shape = CircleShape,
                                color = Color(colorVal),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f))
                            ) {}
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CmSecondaryButton("Reset All", onClick = { draft = PredefinedThemes.all.first().copy(name = "Custom Theme") }, modifier = Modifier.weight(1f))
                    CmSecondaryButton("Export JSON", onClick = {
                        val exported = container.themeRepository.exportThemeJson(draft)
                        clipboard.setText(AnnotatedString(exported))
                        scope.launch { snackbar.showSnackbar("Theme JSON copied to clipboard") }
                    }, modifier = Modifier.weight(1f))
                }
                CmSecondaryButton("Import Theme JSON", icon = Icons.Rounded.FileUpload, onClick = { showImportDialog = true }, modifier = Modifier.fillMaxWidth())
                CmPrimaryButton(
                    text = "Save & Apply Theme",
                    onClick = {
                        scope.launch {
                            val saved = container.themeRepository.saveCustomTheme(draft.copy(name = draft.name.ifBlank { "Custom Theme" }))
                            container.settingsDataStore.updateSettings { it.copy(selectedThemeId = saved.id) }
                            snackbar.showSnackbar("Saved & applied '${saved.name}'!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    val currentPick = pickingTarget
    if (currentPick != null) {
        ColorPickerDialog(
            propertyName = currentPick.first,
            initialColor = currentPick.second,
            defaultColor = PredefinedThemes.all.first().primaryColor,
            onApply = { chosen ->
                draft = when {
                    pickingKey.startsWith("ball_") -> {
                        val idx = pickingKey.removePrefix("ball_").toIntOrNull() ?: 0
                        val mutable = draft.ballColors.toMutableList()
                        if (idx in mutable.indices) mutable[idx] = chosen
                        draft.copy(ballColors = mutable)
                    }
                    pickingKey == "primary" -> draft.copy(primaryColor = chosen)
                    pickingKey == "secondary" -> draft.copy(secondaryColor = chosen)
                    pickingKey == "accent" -> draft.copy(accentColor = chosen)
                    pickingKey == "background" -> draft.copy(backgroundColor = chosen)
                    pickingKey == "surface" -> draft.copy(surfaceColor = chosen)
                    pickingKey == "card" -> draft.copy(cardColor = chosen)
                    pickingKey == "button" -> draft.copy(buttonColor = chosen)
                    pickingKey == "text" -> draft.copy(textColor = chosen)
                    pickingKey == "progress" -> draft.copy(progressIndicatorColor = chosen)
                    pickingKey == "navigation" -> draft.copy(navigationColor = chosen)
                    pickingKey == "dialog" -> draft.copy(dialogColor = chosen)
                    pickingKey == "boardStart" -> draft.copy(boardBackgroundStart = chosen)
                    pickingKey == "boardEnd" -> draft.copy(boardBackgroundEnd = chosen)
                    pickingKey == "tubeGlass" -> draft.copy(tubeGlassColor = chosen)
                    pickingKey == "tubeBorder" -> draft.copy(tubeBorderColor = chosen)
                    pickingKey == "tubeHighlight" -> draft.copy(tubeHighlightColor = chosen)
                    pickingKey == "selection" -> draft.copy(selectionIndicatorColor = chosen)
                    pickingKey == "emptyTube" -> draft.copy(emptyTubeColor = chosen)
                    else -> draft
                }
                pickingTarget = null
            },
            onDismiss = { pickingTarget = null }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = Color(activeTokens.dialogColor),
            title = { Text("Import Theme JSON", color = Color(activeTokens.textColor)) },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    label = { Text("Paste Theme JSON") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                CmPrimaryButton("Import", onClick = {
                    scope.launch {
                        val res = container.themeRepository.importThemeJson(importJsonText)
                        showImportDialog = false
                        res.fold(
                            onSuccess = {
                                draft = it
                                snackbar.showSnackbar("Imported '${it.name}'")
                            },
                            onFailure = { snackbar.showSnackbar("Invalid JSON: ${it.message}") }
                        )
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
fun ColorCustomizationScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    var pickingIndex by remember { mutableStateOf<Int?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Ball Colour Palette", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tokens.ballColors.forEachIndexed { idx, argb ->
                    CmGlassCard(onClick = { pickingIndex = idx }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Ball Colour #${idx + 1}", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(ColorUtils.formatHex(argb), style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                                Box(Modifier.size(28.dp).clip(CircleShape).background(Color(argb)))
                            }
                        }
                    }
                }
            }
        }
    }

    val idx = pickingIndex
    if (idx != null) {
        ColorPickerDialog(
            propertyName = "Ball #${idx + 1}",
            initialColor = tokens.ballColors[idx],
            defaultColor = PredefinedThemes.defaultBallColors[idx],
            onApply = { chosen ->
                pickingIndex = null
                scope.launch {
                    val updatedList = tokens.ballColors.toMutableList().apply { this[idx] = chosen }
                    val saved = container.themeRepository.saveCustomTheme(
                        tokens.copy(id = "custom_palette_${tokens.id}", name = "${tokens.name} Palette", ballColors = updatedList)
                    )
                    container.settingsDataStore.updateSettings { it.copy(selectedThemeId = saved.id) }
                    snackbar.showSnackbar("Updated Ball Colour #${idx + 1}")
                }
            },
            onDismiss = { pickingIndex = null }
        )
    }
}

@Composable
fun BallCustomizationScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = null)
    val unlocked by container.economyRepository.observeUnlockedKeys().collectAsState(initial = emptySet())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Ball Skins", onBack = onBack, coins = stats?.coins) },
        snackbarHost = { SnackbarHost(snackbar) },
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
                BallSkin.entries.forEach { skin ->
                    val key = "ball:${skin.name}"
                    val isUnlocked = skin.unlockCoins == 0 || key in unlocked
                    val isSelected = settings?.selectedBallSkin == skin
                    CmGlassCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BallGraphic(
                                ball = BallItem(0),
                                ballColors = tokens.ballColors,
                                skin = skin,
                                showPattern = false,
                                modifier = Modifier.size(44.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.displayName, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(skin.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Color(0xFF06D6A0))
                            } else if (isUnlocked) {
                                CmSecondaryButton("Select", onClick = {
                                    container.soundManager.playButton()
                                    scope.launch {
                                        container.settingsDataStore.updateSettings { it.copy(selectedBallSkin = skin) }
                                    }
                                })
                            } else {
                                CmPrimaryButton("${skin.unlockCoins}", onClick = {
                                    scope.launch {
                                        val res = container.economyRepository.unlockShopItem(key, "${skin.displayName} Ball Skin", skin.unlockCoins)
                                        res.fold(
                                            onSuccess = {
                                                container.soundManager.playUnlock()
                                                container.settingsDataStore.updateSettings { it.copy(selectedBallSkin = skin) }
                                                snackbar.showSnackbar("Unlocked ${skin.displayName}!")
                                            },
                                            onFailure = {
                                                container.soundManager.playInvalid()
                                                snackbar.showSnackbar(it.message ?: "Not enough coins")
                                            }
                                        )
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TubeCustomizationScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = null)
    val unlocked by container.economyRepository.observeUnlockedKeys().collectAsState(initial = emptySet())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Tube Skins", onBack = onBack, coins = stats?.coins) },
        snackbarHost = { SnackbarHost(snackbar) },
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
                TubeSkin.entries.forEach { skin ->
                    val key = "tube:${skin.name}"
                    val isUnlocked = skin.unlockCoins == 0 || key in unlocked
                    val isSelected = settings?.selectedTubeSkin == skin
                    CmGlassCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TubeItem(
                                tube = TubeState(0, 4, listOf(BallItem(0), BallItem(1))),
                                isSelected = false,
                                isValidDestination = false,
                                isHintSource = false,
                                isHintDest = false,
                                isComplete = false,
                                invalidShakeTrigger = 0,
                                tubeWidth = 42.dp,
                                tubeHeight = 96.dp,
                                onTap = {}
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.displayName, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(skin.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Color(0xFF06D6A0))
                            } else if (isUnlocked) {
                                CmSecondaryButton("Select", onClick = {
                                    container.soundManager.playButton()
                                    scope.launch {
                                        container.settingsDataStore.updateSettings { it.copy(selectedTubeSkin = skin) }
                                    }
                                })
                            } else {
                                CmPrimaryButton("${skin.unlockCoins}", onClick = {
                                    scope.launch {
                                        val res = container.economyRepository.unlockShopItem(key, "${skin.displayName} Tube Skin", skin.unlockCoins)
                                        res.fold(
                                            onSuccess = {
                                                container.soundManager.playUnlock()
                                                container.settingsDataStore.updateSettings { it.copy(selectedTubeSkin = skin) }
                                                snackbar.showSnackbar("Unlocked ${skin.displayName}!")
                                            },
                                            onFailure = {
                                                container.soundManager.playInvalid()
                                                snackbar.showSnackbar(it.message ?: "Not enough coins")
                                            }
                                        )
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackgroundCustomizationScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Board Backgrounds", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(tokens.boardBackgroundStart), Color(tokens.boardBackgroundEnd)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Current Board Gradient", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                }
                CmSecondaryButton("Pick Top Gradient Colour", onClick = { pickStart = true }, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Pick Bottom Gradient Colour", onClick = { pickEnd = true }, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (pickStart || pickEnd) {
        ColorPickerDialog(
            propertyName = if (pickStart) "Board Top" else "Board Bottom",
            initialColor = if (pickStart) tokens.boardBackgroundStart else tokens.boardBackgroundEnd,
            defaultColor = PredefinedThemes.all.first().boardBackgroundStart,
            onApply = { chosen ->
                val isStart = pickStart
                pickStart = false
                pickEnd = false
                scope.launch {
                    val updated = if (isStart) tokens.copy(boardBackgroundStart = chosen) else tokens.copy(boardBackgroundEnd = chosen)
                    val saved = container.themeRepository.saveCustomTheme(
                        updated.copy(id = "custom_bg_${tokens.id}", name = "${tokens.name} BG")
                    )
                    container.settingsDataStore.updateSettings { it.copy(selectedThemeId = saved.id) }
                }
            },
            onDismiss = { pickStart = false; pickEnd = false }
        )
    }
}

@Composable
fun AnimationSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    val s = settings ?: return

    Scaffold(
        topBar = { CmTopBar(title = "Animation Settings", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmGlassCard {
                    Text("Animation Speed: ${String.format("%.1fx", s.animationSpeedMultiplier)}", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    Slider(
                        value = s.animationSpeedMultiplier,
                        onValueChange = { v -> scope.launch { container.settingsDataStore.updateSettings { it.copy(animationSpeedMultiplier = v) } } },
                        valueRange = 0.5f..2.0f
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Animation Intensity: ${(s.animationIntensity * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    Slider(
                        value = s.animationIntensity,
                        onValueChange = { v -> scope.launch { container.settingsDataStore.updateSettings { it.copy(animationIntensity = v) } } },
                        valueRange = 0.3f..1.5f
                    )
                }
                CmGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Ambient Background Effects", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Text("Animated light orbs & floating particles", style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                        }
                        Switch(checked = s.backgroundEffectsEnabled, onCheckedChange = { c -> scope.launch { container.settingsDataStore.updateSettings { it.copy(backgroundEffectsEnabled = c) } } })
                    }
                }
                CmGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Victory Confetti & Particles", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Text("Show celebratory particle effects on win", style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                        }
                        Switch(checked = s.particleEffectsEnabled, onCheckedChange = { c -> scope.launch { container.settingsDataStore.updateSettings { it.copy(particleEffectsEnabled = c) } } })
                    }
                }
                CmGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Reduced Motion", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Text("Minimize motion and disable shake/confetti", style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                        }
                        Switch(checked = s.reducedMotion, onCheckedChange = { c -> scope.launch { container.settingsDataStore.updateSettings { it.copy(reducedMotion = c) } } })
                    }
                }
                CmGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Low Effects Mode", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Text("Disable heavy glows and particle bursts for 60 FPS battery savings", style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                        }
                        Switch(checked = s.lowEffectsMode, onCheckedChange = { c -> scope.launch { container.settingsDataStore.updateSettings { it.copy(lowEffectsMode = c) } } })
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeCollectionScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onPreviewTheme: (String) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = null)
    val unlocked by container.economyRepository.observeUnlockedKeys().collectAsState(initial = emptySet())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)

    Scaffold(
        topBar = { CmTopBar(title = "Theme Collection", onBack = onBack, coins = stats?.coins) },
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
                PredefinedThemes.all.forEach { theme ->
                    val isUnlocked = theme.unlockCoins == 0 || "theme:${theme.id}" in unlocked
                    val isActive = settings?.selectedThemeId == theme.id
                    CmGlassCard(onClick = { onPreviewTheme(theme.id) }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(
                                    if (isActive) "Active Theme" else if (isUnlocked) "Unlocked" else "Unlock for ${theme.unlockCoins} coins",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isActive) Color(0xFF06D6A0) else Color(tokens.secondaryColor)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(theme.primaryColor, theme.secondaryColor, theme.accentColor, theme.boardBackgroundEnd).forEach { c ->
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(Color(c)))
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
fun ThemePreviewScreen(
    container: AppContainer,
    themeId: String,
    onBack: () -> Unit
) {
    val customThemes by container.themeRepository.observeCustomThemes().collectAsState(initial = emptyList())
    val previewTokens = customThemes.firstOrNull { it.id == themeId } ?: PredefinedThemes.byId(themeId)
    val unlocked by container.economyRepository.observeUnlockedKeys().collectAsState(initial = emptySet())
    val isUnlocked = previewTokens.unlockCoins == 0 || "theme:${previewTokens.id}" in unlocked || customThemes.any { it.id == themeId }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Preview: ${previewTokens.name}", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(Color(previewTokens.backgroundColor), Color(previewTokens.surfaceColor))))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(previewTokens.cardColor),
                    border = BorderStroke(1.dp, Color(previewTokens.primaryColor).copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color(previewTokens.boardBackgroundStart), Color(previewTokens.boardBackgroundEnd))))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(previewTokens.name, style = MaterialTheme.typography.headlineMedium, color = Color(previewTokens.textColor))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            previewTokens.ballColors.take(6).forEach { c ->
                                Box(Modifier.size(34.dp).clip(CircleShape).background(Color(c)))
                            }
                        }
                    }
                }

                CmPrimaryButton(
                    text = if (isUnlocked) "Apply ${previewTokens.name}" else "Unlock & Apply (${previewTokens.unlockCoins} Coins)",
                    onClick = {
                        scope.launch {
                            if (isUnlocked) {
                                container.settingsDataStore.updateSettings { it.copy(selectedThemeId = previewTokens.id) }
                                snackbar.showSnackbar("Applied ${previewTokens.name}!")
                            } else {
                                val res = container.economyRepository.unlockShopItem("theme:${previewTokens.id}", previewTokens.name, previewTokens.unlockCoins)
                                res.fold(
                                    onSuccess = {
                                        container.settingsDataStore.updateSettings { it.copy(selectedThemeId = previewTokens.id) }
                                        snackbar.showSnackbar("Unlocked & applied ${previewTokens.name}!")
                                    },
                                    onFailure = { snackbar.showSnackbar(it.message ?: "Insufficient coins") }
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun CustomThemeManagementScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onEditTheme: (String) -> Unit,
    onCreateNew: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val customThemes by container.themeRepository.observeCustomThemes().collectAsState(initial = emptyList())
    var deletingId by remember { mutableStateOf<String?>(null) }
    var renamingPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Custom Themes", onBack = onBack) },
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
                CmPrimaryButton("Create New Custom Theme", onClick = onCreateNew, modifier = Modifier.fillMaxWidth())
                if (customThemes.isEmpty()) {
                    CmEmptyState("No Custom Themes Yet", "Create a theme in the Studio or import one via JSON.")
                } else {
                    customThemes.forEach { theme ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                    Text(if (theme.isDark) "Dark Palette" else "Light Palette", style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.65f))
                                }
                                Row {
                                    IconButton(onClick = { renamingPair = theme.id to theme.name }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = Color(tokens.secondaryColor))
                                    }
                                    IconButton(onClick = { onEditTheme(theme.id) }) {
                                        Icon(Icons.Rounded.Brush, contentDescription = "Edit", tint = Color(tokens.primaryColor))
                                    }
                                    IconButton(onClick = { deletingId = theme.id }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFFF5A79))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val delId = deletingId
    if (delId != null) {
        CmConfirmDialog(
            title = "Delete Custom Theme?",
            message = "This custom theme will be permanently removed.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                deletingId = null
                scope.launch { container.themeRepository.deleteCustomTheme(delId) }
            },
            onDismiss = { deletingId = null }
        )
    }

    val ren = renamingPair
    if (ren != null) {
        var newName by remember(ren) { mutableStateOf(ren.second) }
        AlertDialog(
            onDismissRequest = { renamingPair = null },
            containerColor = Color(tokens.dialogColor),
            title = { Text("Rename Theme", color = Color(tokens.textColor)) },
            text = {
                OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true)
            },
            confirmButton = {
                CmPrimaryButton("Save", onClick = {
                    scope.launch {
                        container.themeRepository.renameCustomTheme(ren.first, newName)
                        renamingPair = null
                    }
                })
            },
            dismissButton = {
                TextButton(onClick = { renamingPair = null }) { Text("Cancel") }
            }
        )
    }
}
