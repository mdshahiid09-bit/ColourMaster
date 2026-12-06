package com.colourmaster.shahid.free.features.update

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.colourmaster.shahid.free.BuildConfig
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.components.rememberPressScale
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.update.AppUpdateState
import com.colourmaster.shahid.free.core.update.ReleaseInfo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ForcedUpdateScreen(
    container: AppContainer,
    updateState: AppUpdateState
) {
    // Forced full-screen update: block system back button
    BackHandler(enabled = true) {}

    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                container.updateManager.refreshInstallPermissionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(updateState) {
        when (updateState) {
            is AppUpdateState.Downloaded -> {
                container.soundManager.playReward()
                container.hapticManager.vibrateSuccess()
            }
            is AppUpdateState.Error -> {
                container.soundManager.playInvalid()
                container.hapticManager.vibrateInvalid()
            }
            else -> Unit
        }
    }

    val release: ReleaseInfo? = when (updateState) {
        is AppUpdateState.Available -> updateState.release
        is AppUpdateState.Downloading -> updateState.release
        is AppUpdateState.Downloaded -> updateState.release
        is AppUpdateState.Error -> updateState.release
        else -> null
    }

    val infiniteTransition = rememberInfiniteTransition(label = "update_bg_anim")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val shimmerFraction by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A061A),
                        Color(0xFF190C36),
                        Color(0xFF0E1432)
                    )
                )
            )
            .systemBarsPadding()
    ) {
        // Floating cosmic orbs background
        if (!settings.reducedMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val rad = Math.toRadians(orbitAngle.toDouble())
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF9D4EDD).copy(alpha = 0.28f), Color.Transparent)
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * 0.25f + cos(rad).toFloat() * 24f, h * 0.18f + sin(rad).toFloat() * 20f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF00BBF9).copy(alpha = 0.24f), Color.Transparent)
                    ),
                    radius = w * 0.50f,
                    center = Offset(w * 0.78f - sin(rad).toFloat() * 22f, h * 0.76f + cos(rad).toFloat() * 18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFF4D8D).copy(alpha = 0.18f), Color.Transparent)
                    ),
                    radius = w * 0.36f,
                    center = Offset(w * 0.5f, h * 0.45f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Tag
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFFBE0B).copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color(0xFFFFD166).copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "REQUIRED UPDATE AVAILABLE",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFE066),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Central Animated Orbital Medallion / Progress Ring
            Box(
                modifier = Modifier.size(156.dp),
                contentAlignment = Alignment.Center
            ) {
                val targetProgress = when (updateState) {
                    is AppUpdateState.Downloading -> updateState.progress
                    is AppUpdateState.Downloaded -> 1f
                    else -> 0f
                }
                val smoothProgress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "ring_progress"
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 8.dp.toPx()
                    val pad = strokeW / 2f + 6.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    val topLeft = Offset(pad, pad)

                    // Outer ambient track
                    drawArc(
                        color = Color.White.copy(alpha = 0.10f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

                    if (updateState is AppUpdateState.Downloading || updateState is AppUpdateState.Downloaded) {
                        val sweep = (smoothProgress * 360f).coerceAtLeast(8f)
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFF00BBF9),
                                    Color(0xFF9D4EDD),
                                    Color(0xFFFF4D8D),
                                    Color(0xFFFFBE0B),
                                    Color(0xFF00BBF9)
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    } else if (!settings.reducedMotion) {
                        rotate(degrees = orbitAngle) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFF00BBF9),
                                        Color(0xFFFF4D8D),
                                        Color.Transparent
                                    )
                                ),
                                startAngle = 0f,
                                sweepAngle = 220f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }

                // Inner glowing badge
                val innerScale = if (settings.reducedMotion || updateState is AppUpdateState.Downloading) 1f else pulseScale
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF231347),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(Color(0xFF00BBF9), Color(0xFFFF4D8D)))
                    ),
                    modifier = Modifier
                        .size(106.dp)
                        .scale(innerScale)
                        .shadow(16.dp, CircleShape, ambientColor = Color(0xFF9D4EDD), spotColor = Color(0xFF00BBF9))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = when (updateState) {
                                is AppUpdateState.Downloading -> "downloading"
                                is AppUpdateState.Downloaded -> "downloaded"
                                is AppUpdateState.Error -> "error"
                                else -> "available"
                            },
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(150))
                            },
                            label = "center_icon"
                        ) { phase ->
                            when (phase) {
                                "downloading" -> {
                                    val pct = ((updateState as? AppUpdateState.Downloading)?.progress ?: 0f) * 100f
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${pct.toInt()}%",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "DOWNLOADING",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = Color(0xFF72EFDD),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                "downloaded" -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Downloaded",
                                    tint = Color(0xFF06D6A0),
                                    modifier = Modifier.size(54.dp)
                                )
                                "error" -> Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Error",
                                    tint = Color(0xFFFF5A79),
                                    modifier = Modifier.size(50.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = "Update Available",
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Title & Version Comparison Pill
            Text(
                text = release?.title ?: "New Update Ready",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))

            if (release != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF9D4EDD).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF00BBF9),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "v${release.versionName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF06D6A0),
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (release.apkSizeBytes > 0L) {
                            Text(
                                text = "• ${formatBytes(release.apkSizeBytes)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFD166)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Glass Release Notes / Status Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E123B).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, Color(0xFF9D4EDD).copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "What's New",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF72EFDD),
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = release?.releaseNotes ?: "A new version of Colour Master is ready to install.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    // Live Animated Download Progress Bar
                    if (updateState is AppUpdateState.Downloading) {
                        Spacer(Modifier.height(4.dp))
                        AnimatedNeonProgressBar(
                            progress = updateState.progress,
                            shimmerFraction = shimmerFraction,
                            reducedMotion = settings.reducedMotion
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val totalStr = if (updateState.totalBytes > 0L) formatBytes(updateState.totalBytes) else "..."
                            Text(
                                text = "${formatBytes(updateState.downloadedBytes)} / $totalStr",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Text(
                                text = if (updateState.speedBytesPerSec > 0L) "${formatBytes(updateState.speedBytesPerSec)}/s" else "Connecting...",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF72EFDD),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (updateState is AppUpdateState.Downloaded) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF06D6A0).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFF06D6A0).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (updateState.needsInstallPermission) Icons.Rounded.Security else Icons.Rounded.InstallMobile,
                                    contentDescription = null,
                                    tint = Color(0xFF06D6A0)
                                )
                                Text(
                                    text = if (updateState.needsInstallPermission) {
                                        "Download complete! Enable 'Allow from this source' in Settings, then tap Install Update."
                                    } else {
                                        "Download complete! Tap below to install Colour Master v${updateState.release.versionName}."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    } else if (updateState is AppUpdateState.Error) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFF5A79).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFFF5A79).copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = updateState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFB3C1),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Primary Action Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (updateState) {
                    is AppUpdateState.Available -> {
                        UpdateGradientButton(
                            text = "Download & Update",
                            icon = Icons.Rounded.Download,
                            colors = listOf(Color(0xFF7B2CBF), Color(0xFFE03E8C), Color(0xFFFF6B9E)),
                            reducedMotion = settings.reducedMotion,
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playButton()
                                container.updateManager.startDownload(updateState.release)
                            }
                        )
                    }
                    is AppUpdateState.Downloading -> {
                        TextButton(
                            onClick = {
                                container.soundManager.playButton()
                                container.updateManager.cancelDownload()
                            }
                        ) {
                            Text("Cancel Download", color = Color.White.copy(alpha = 0.72f))
                        }
                    }
                    is AppUpdateState.Downloaded -> {
                        UpdateGradientButton(
                            text = if (updateState.needsInstallPermission) "Allow & Install Update" else "Install Update Now",
                            icon = Icons.Rounded.InstallMobile,
                            colors = listOf(Color(0xFF06D6A0), Color(0xFF00BBF9)),
                            reducedMotion = settings.reducedMotion,
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playButton()
                                container.updateManager.installDownloadedApk(context)
                            }
                        )
                    }
                    is AppUpdateState.Error -> {
                        UpdateGradientButton(
                            text = "Retry Download",
                            icon = Icons.Rounded.Refresh,
                            colors = listOf(Color(0xFFFF4D8D), Color(0xFFFFBE0B)),
                            reducedMotion = settings.reducedMotion,
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playButton()
                                val rel = updateState.release
                                if (rel != null) {
                                    container.updateManager.startDownload(rel)
                                } else {
                                    container.updateManager.checkForUpdates(manual = true)
                                }
                            }
                        )
                    }
                    else -> Unit
                }

                Text(
                    text = "This update is required to continue playing Colour Master.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.56f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AnimatedNeonProgressBar(
    progress: Float,
    shimmerFraction: Float,
    reducedMotion: Boolean
) {
    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 350f),
        label = "bar_progress"
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
    ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color.White.copy(alpha = 0.12f),
            size = size,
            cornerRadius = CornerRadius(h / 2f, h / 2f)
        )
        val fillW = (w * smoothProgress).coerceAtLeast(if (smoothProgress > 0f) h else 0f)
        if (fillW > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF00BBF9), Color(0xFF9D4EDD), Color(0xFFFF4D8D), Color(0xFFFFBE0B))
                ),
                size = Size(fillW, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            if (!reducedMotion) {
                val shimmerX = fillW * shimmerFraction
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.45f), Color.Transparent),
                        startX = shimmerX - 45f,
                        endX = shimmerX + 45f
                    ),
                    size = Size(fillW, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
            }
        }
    }
}

@Composable
private fun UpdateGradientButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colors: List<Color>,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val scale by rememberPressScale(interaction, reducedMotion, 0.96f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = colors.first(), spotColor = colors.last())
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(colors))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, Color(0xFFFFD166).copy(alpha = 0.8f)),
            modifier = Modifier.matchParentSize()
        ) {}
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format("%.2f MB", mb)
}
