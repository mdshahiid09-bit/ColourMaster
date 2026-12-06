package com.colourmaster.shahid.free.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.colourmaster.shahid.free.core.common.ColorUtils
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.features.customization.PredefinedThemes
import com.colourmaster.shahid.free.features.customization.ThemePaletteTokens

val LocalThemeTokens = staticCompositionLocalOf { PredefinedThemes.all.first() }
val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

@Composable
fun ColourMasterTheme(
    tokens: ThemePaletteTokens = PredefinedThemes.all.first(),
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val primary = Color(tokens.primaryColor)
    val secondary = Color(tokens.secondaryColor)
    val tertiary = Color(tokens.accentColor)
    val background = Color(tokens.backgroundColor)
    val surface = Color(tokens.surfaceColor)
    val surfaceVariant = Color(tokens.cardColor)
    val onBackground = Color(tokens.textColor)
    val onPrimary = ColorUtils.contrastTextOn(tokens.primaryColor)

    val colorScheme = if (tokens.isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            secondary = secondary,
            onSecondary = ColorUtils.contrastTextOn(tokens.secondaryColor),
            tertiary = tertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onBackground,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onBackground.copy(alpha = 0.78f),
            outline = Color(tokens.tubeBorderColor)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            secondary = secondary,
            onSecondary = ColorUtils.contrastTextOn(tokens.secondaryColor),
            tertiary = tertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onBackground,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onBackground.copy(alpha = 0.75f),
            outline = Color(tokens.tubeBorderColor)
        )
    }

    val scale = if (settings.largerText) 1.15f else 1.0f
    val typography = Typography(
        displaySmall = TextStyle(fontSize = (32 * scale).sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        headlineMedium = TextStyle(fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold),
        headlineSmall = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.SemiBold),
        titleLarge = TextStyle(fontSize = (18 * scale).sp, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(fontSize = (16 * scale).sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = (15 * scale).sp, fontWeight = FontWeight.Normal, lineHeight = (22 * scale).sp),
        bodyMedium = TextStyle(fontSize = (13.5f * scale).sp, fontWeight = FontWeight.Normal, lineHeight = (19 * scale).sp),
        labelLarge = TextStyle(fontSize = (14 * scale).sp, fontWeight = FontWeight.SemiBold),
        labelMedium = TextStyle(fontSize = (12 * scale).sp, fontWeight = FontWeight.Medium),
        labelSmall = TextStyle(fontSize = (11 * scale).sp, fontWeight = FontWeight.Medium)
    )

    CompositionLocalProvider(
        LocalThemeTokens provides tokens,
        LocalAppSettings provides settings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
