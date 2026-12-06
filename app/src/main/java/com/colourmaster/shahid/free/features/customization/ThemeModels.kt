package com.colourmaster.shahid.free.features.customization

import kotlinx.serialization.Serializable

@Serializable
enum class BallSkin(
    val displayName: String,
    val description: String,
    val unlockCoins: Int
) {
    GLOSSY("Glossy", "Classic specular shine with crisp highlights", 0),
    MATTE("Matte", "Soft satin finish with gentle shading", 0),
    METALLIC("Metallic", "Brushed chrome sheen and rich reflections", 150),
    NEON("Neon", "Electric glowing core with luminous halo", 200),
    GRADIENT("Gradient", "Smooth multi-stop colour blend", 180),
    CRYSTAL("Crystal", "Faceted gem reflections and inner sparkle", 250),
    PEARL("Pearl", "Iridescent soft-luster finish", 300),
    RAINBOW("Rainbow", "Prismatic shimmer rim over each colour", 400)
}

@Serializable
enum class TubeSkin(
    val displayName: String,
    val description: String,
    val unlockCoins: Int
) {
    CLASSIC_GLASS("Classic Glass", "Clear laboratory-style rounded glass", 0),
    CRYSTAL_GLASS("Crystal Glass", "Sharp faceted edges with bright rim", 150),
    NEON_GLASS("Neon Glass", "Glowing neon border and aura", 220),
    FROSTED_GLASS("Frosted Glass", "Translucent matte-ice finish", 180),
    COLOURED_GLASS("Coloured Glass", "Tinted glass matching your theme", 250),
    PREMIUM_TRANSPARENT("Premium Transparent", "Ultra-clean studio glass with double specular", 350)
}

@Serializable
data class ThemePaletteTokens(
    val id: String,
    val name: String,
    val isDark: Boolean = true,
    val unlockCoins: Int = 0,
    // Global Interface Colours
    val primaryColor: Long,
    val secondaryColor: Long,
    val accentColor: Long,
    val backgroundColor: Long,
    val surfaceColor: Long,
    val cardColor: Long,
    val buttonColor: Long,
    val textColor: Long,
    val progressIndicatorColor: Long,
    val navigationColor: Long,
    val dialogColor: Long,
    // Game Board Colours
    val boardBackgroundStart: Long,
    val boardBackgroundEnd: Long,
    val tubeGlassColor: Long,
    val tubeBorderColor: Long,
    val tubeHighlightColor: Long,
    val selectionIndicatorColor: Long,
    val emptyTubeColor: Long,
    val winEffectColors: List<Long>,
    val ballColors: List<Long>
)

@Serializable
data class ColorCustomizationProperty(
    val key: String,
    val label: String,
    val category: String
)

object ThemeValidation {
    fun validateAndParseJson(jsonString: String): Result<ThemePaletteTokens> {
        return runCatching {
            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            val parsed = json.decodeFromString<ThemePaletteTokens>(jsonString)
            require(parsed.name.isNotBlank()) { "Theme name cannot be blank" }
            require(parsed.ballColors.size >= 12) { "Theme must define at least 12 ball colours" }
            require(parsed.winEffectColors.isNotEmpty()) { "Theme must define win effect colours" }
            parsed
        }
    }
}
