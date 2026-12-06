package com.colourmaster.shahid.free.features.customization

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import kotlinx.coroutines.launch

@Composable
fun PlayerAvatarBadge(
    avatarIndex: Int,
    size: Dp = 44.dp,
    onClick: (() -> Unit)? = null
) {
    val tokens = LocalThemeTokens.current
    val palettes = listOf(
        Color(0xFF6C63FF) to Color(0xFF00D2FF),
        Color(0xFFFF4D6D) to Color(0xFFFFBE0B),
        Color(0xFF06D6A0) to Color(0xFF118AB2),
        Color(0xFF9B5DE5) to Color(0xFFF15BB5),
        Color(0xFFFF7B00) to Color(0xFFFFD166),
        Color(0xFF3A86FF) to Color(0xFF8338EC),
        Color(0xFF00F5D4) to Color(0xFF00BBF9),
        Color(0xFFF5C451) to Color(0xFFFF8F00)
    )
    val (c1, c2) = palettes[avatarIndex.mod(palettes.size)]

    Surface(
        shape = CircleShape,
        border = BorderStroke(2.dp, Color(tokens.accentColor).copy(alpha = 0.85f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.linearGradient(listOf(c1, c2), start = Offset.Zero, end = Offset(this.size.width, this.size.height))
            )
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension * 0.28f
            when (avatarIndex.mod(4)) {
                0 -> {
                    // Gem diamond emblem
                    val p = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(p, Color.White.copy(alpha = 0.9f))
                }
                1 -> {
                    // Concentric orb rings
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = r * 0.55f, center = Offset(cx, cy))
                    drawCircle(Color.White.copy(alpha = 0.6f), radius = r * 1.05f, center = Offset(cx, cy), style = Stroke(width = 3f))
                }
                2 -> {
                    // Tri-sphere cluster
                    drawCircle(Color.White.copy(alpha = 0.92f), radius = r * 0.48f, center = Offset(cx, cy - r * 0.45f))
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.48f, center = Offset(cx - r * 0.45f, cy + r * 0.35f))
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.48f, center = Offset(cx + r * 0.45f, cy + r * 0.35f))
                }
                else -> {
                    // Hexagon crest
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val angle = Math.toRadians(60.0 * i - 30.0)
                            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
                            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(hex, Color.White.copy(alpha = 0.9f), style = Stroke(width = 4f))
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.35f, center = Offset(cx, cy))
                }
            }
        }
    }
}

@Composable
fun AvatarCustomizationScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    var nameInput by remember(settings.playerName) { mutableStateOf(settings.playerName) }
    var selectedAvatar by remember(settings.playerAvatarIndex) { mutableIntStateOf(settings.playerAvatarIndex) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Player Profile & Avatar", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CmGlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerAvatarBadge(avatarIndex = selectedAvatar, size = 84.dp)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it.take(24) },
                            label = { Text("Player Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text("Choose Avatar Emblem", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(8) { idx ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selectedAvatar == idx) Color(tokens.primaryColor).copy(alpha = 0.25f) else Color(tokens.cardColor),
                            border = BorderStroke(
                                2.dp,
                                if (selectedAvatar == idx) Color(tokens.accentColor) else Color.Transparent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedAvatar = idx }
                        ) {
                            Box(
                                modifier = Modifier.padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PlayerAvatarBadge(avatarIndex = idx, size = 52.dp)
                            }
                        }
                    }
                }

                CmPrimaryButton(
                    text = "Save Profile",
                    onClick = {
                        scope.launch {
                            container.settingsDataStore.updateSettings {
                                it.copy(
                                    playerName = nameInput.ifBlank { "Player" },
                                    playerAvatarIndex = selectedAvatar
                                )
                            }
                            snackbar.showSnackbar("Profile saved!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
