package com.colourmaster.shahid.free.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.ui.AmbientBackgroundLayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CmTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    coins: Int? = null,
    onCoinsClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalThemeTokens.current
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(tokens.textColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(tokens.textColor).copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(tokens.textColor)
                    )
                }
            }
        },
        actions = {
            if (coins != null) {
                CmCoinBadge(coins = coins, onClick = onCoinsClick)
                Spacer(Modifier.width(8.dp))
            }
            actions()
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(tokens.navigationColor).copy(alpha = 0.85f)
        )
    )
}

@Composable
fun CmCoinBadge(
    coins: Int,
    onClick: (() -> Unit)? = null
) {
    val tokens = LocalThemeTokens.current
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(tokens.cardColor),
        border = BorderStroke(1.2.dp, Color(tokens.accentColor).copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coins",
                tint = Color(tokens.accentColor),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = Color(tokens.textColor),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CmGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalThemeTokens.current
    val baseCard = Color(tokens.cardColor)
    val stroke = borderColor ?: Color(tokens.primaryColor).copy(alpha = 0.30f)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = baseCard.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, stroke),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (tokens.isDark) 0.08f else 0.45f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun CmScreenBackground(
    modifier: Modifier = Modifier,
    mode: GameMode? = null,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        AmbientBackgroundLayer(mode = mode, modifier = Modifier.fillMaxSize())
        content()
    }
}

@Composable
fun CmSectionHeader(
    title: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(tokens.primaryColor).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(tokens.primaryColor),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color(tokens.textColor)
        )
    }
}
