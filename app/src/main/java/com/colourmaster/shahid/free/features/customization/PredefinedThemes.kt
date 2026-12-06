package com.colourmaster.shahid.free.features.customization

object PredefinedThemes {

    val defaultBallColors = listOf(
        0xFFFF4D6D, // Coral Red
        0xFF3A86FF, // Royal Blue
        0xFFFFBE0B, // Amber Gold
        0xFF06D6A0, // Mint Emerald
        0xFF9B5DE5, // Vivid Violet
        0xFFFF7B00, // Tangerine
        0xFF00BBF9, // Sky Cyan
        0xFFF15BB5, // Magenta Pink
        0xFF8AC926, // Lime Green
        0xFF64DFDF, // Aqua Teal
        0xFFE63946, // Crimson
        0xFF4361EE, // Indigo
        0xFFFEC89A, // Peach
        0xFFB5E48C  // Sage
    )

    val colorBlindBallColors = listOf(
        0xFFE69F00, // Orange
        0xFF56B4E9, // Sky Blue
        0xFF009E73, // Bluish Green
        0xFFF0E442, // Yellow
        0xFF0072B2, // Blue
        0xFFD55E00, // Vermilion
        0xFFCC79A7, // Reddish Purple
        0xFFFFFFFF, // Pure White
        0xFF999999, // Neutral Grey
        0xFF882255, // Wine
        0xFF44AA99, // Teal
        0xFF117733, // Forest
        0xFFDDCC77, // Sand
        0xFFAA4499  // Purple
    )

    val all: List<ThemePaletteTokens> = listOf(
        // 1. Classic
        ThemePaletteTokens(
            id = "classic",
            name = "Classic",
            isDark = true,
            unlockCoins = 0,
            primaryColor = 0xFF6C63FF,
            secondaryColor = 0xFF00D2FF,
            accentColor = 0xFFFFB703,
            backgroundColor = 0xFF111322,
            surfaceColor = 0xFF1B1F38,
            cardColor = 0xFF232846,
            buttonColor = 0xFF6C63FF,
            textColor = 0xFFF4F6FF,
            progressIndicatorColor = 0xFF00D2FF,
            navigationColor = 0xFF171A2E,
            dialogColor = 0xFF202542,
            boardBackgroundStart = 0xFF141830,
            boardBackgroundEnd = 0xFF231942,
            tubeGlassColor = 0x26FFFFFF,
            tubeBorderColor = 0x99CBD5E1,
            tubeHighlightColor = 0xFF00D2FF,
            selectionIndicatorColor = 0xFFFFB703,
            emptyTubeColor = 0x1AFFFFFF,
            winEffectColors = listOf(0xFFFF4D6D, 0xFFFFBE0B, 0xFF06D6A0, 0xFF3A86FF),
            ballColors = defaultBallColors
        ),
        // 2. Candy
        ThemePaletteTokens(
            id = "candy",
            name = "Candy",
            isDark = false,
            unlockCoins = 0,
            primaryColor = 0xFFFF4D8D,
            secondaryColor = 0xFF7B2CBF,
            accentColor = 0xFF00BBF9,
            backgroundColor = 0xFFFFF5FA,
            surfaceColor = 0xFFFFFFFF,
            cardColor = 0xFFFFE8F3,
            buttonColor = 0xFFFF4D8D,
            textColor = 0xFF2B193D,
            progressIndicatorColor = 0xFFFF4D8D,
            navigationColor = 0xFFFFF0F7,
            dialogColor = 0xFFFFFFFF,
            boardBackgroundStart = 0xFFFFE5F1,
            boardBackgroundEnd = 0xFFE9E2FF,
            tubeGlassColor = 0x66FFFFFF,
            tubeBorderColor = 0xFFFF99C8,
            tubeHighlightColor = 0xFFFF4D8D,
            selectionIndicatorColor = 0xFF7B2CBF,
            emptyTubeColor = 0x44FFFFFF,
            winEffectColors = listOf(0xFFFF4D8D, 0xFFFFC6FF, 0xFF00BBF9, 0xFFFFD166),
            ballColors = listOf(
                0xFFFF4D8D, 0xFF00BBF9, 0xFFFFD166, 0xFF06D6A0, 0xFF9B5DE5,
                0xFFFF758F, 0xFF4CC9F0, 0xFFB5179E, 0xFF80ED99, 0xFFFF9F1C,
                0xFFE63946, 0xFF5E60CE, 0xFFF77F00, 0xFF38B000
            )
        ),
        // 3. Neon
        ThemePaletteTokens(
            id = "neon",
            name = "Neon",
            isDark = true,
            unlockCoins = 120,
            primaryColor = 0xFF00F5D4,
            secondaryColor = 0xFFFF007F,
            accentColor = 0xFFFEE440,
            backgroundColor = 0xFF070710,
            surfaceColor = 0xFF101022,
            cardColor = 0xFF161630,
            buttonColor = 0xFF00F5D4,
            textColor = 0xFFF0FFFF,
            progressIndicatorColor = 0xFFFF007F,
            navigationColor = 0xFF0B0B1A,
            dialogColor = 0xFF14142B,
            boardBackgroundStart = 0xFF05050D,
            boardBackgroundEnd = 0xFF150826,
            tubeGlassColor = 0x1FFFFFFF,
            tubeBorderColor = 0xCC00F5D4,
            tubeHighlightColor = 0xFFFF007F,
            selectionIndicatorColor = 0xFFFEE440,
            emptyTubeColor = 0x1400F5D4,
            winEffectColors = listOf(0xFF00F5D4, 0xFFFF007F, 0xFFFEE440, 0xFF9B5DE5),
            ballColors = listOf(
                0xFFFF007F, 0xFF00F5D4, 0xFFFEE440, 0xFF00BBF9, 0xFF9B5DE5,
                0xFFFF5400, 0xFF39FF14, 0xFFFF2A85, 0xFF00E5FF, 0xFFFFBE0B,
                0xFFFF1744, 0xFF651FFF, 0xFF76FF03, 0xFFFF9100
            )
        ),
        // 4. Ocean
        ThemePaletteTokens(
            id = "ocean",
            name = "Ocean",
            isDark = true,
            unlockCoins = 100,
            primaryColor = 0xFF00B4D8,
            secondaryColor = 0xFF90E0EF,
            accentColor = 0xFFFFB703,
            backgroundColor = 0xFF071A2F,
            surfaceColor = 0xFF0D2847,
            cardColor = 0xFF12355B,
            buttonColor = 0xFF00B4D8,
            textColor = 0xFFEAF8FF,
            progressIndicatorColor = 0xFF48CAE4,
            navigationColor = 0xFF092038,
            dialogColor = 0xFF103154,
            boardBackgroundStart = 0xFF061A30,
            boardBackgroundEnd = 0xFF0E4D64,
            tubeGlassColor = 0x26CAF0F8,
            tubeBorderColor = 0xAA90E0EF,
            tubeHighlightColor = 0xFF48CAE4,
            selectionIndicatorColor = 0xFFFFB703,
            emptyTubeColor = 0x18CAF0F8,
            winEffectColors = listOf(0xFF00B4D8, 0xFF90E0EF, 0xFFFFB703, 0xFF06D6A0),
            ballColors = defaultBallColors
        ),
        // 5. Forest
        ThemePaletteTokens(
            id = "forest",
            name = "Forest",
            isDark = true,
            unlockCoins = 100,
            primaryColor = 0xFF52B788,
            secondaryColor = 0xFF95D5B2,
            accentColor = 0xFFFFCA3A,
            backgroundColor = 0xFF0B1D13,
            surfaceColor = 0xFF142E20,
            cardColor = 0xFF1C3D2B,
            buttonColor = 0xFF52B788,
            textColor = 0xFFEDF7F1,
            progressIndicatorColor = 0xFF74C69D,
            navigationColor = 0xFF0F2519,
            dialogColor = 0xFF183626,
            boardBackgroundStart = 0xFF0B1F14,
            boardBackgroundEnd = 0xFF1B4332,
            tubeGlassColor = 0x24D8F3DC,
            tubeBorderColor = 0xAA74C69D,
            tubeHighlightColor = 0xFF95D5B2,
            selectionIndicatorColor = 0xFFFFCA3A,
            emptyTubeColor = 0x18D8F3DC,
            winEffectColors = listOf(0xFF52B788, 0xFFFFCA3A, 0xFF95D5B2, 0xFFFF6B6B),
            ballColors = defaultBallColors
        ),
        // 6. Sunset
        ThemePaletteTokens(
            id = "sunset",
            name = "Sunset",
            isDark = true,
            unlockCoins = 150,
            primaryColor = 0xFFFF6B6B,
            secondaryColor = 0xFFFFBE0B,
            accentColor = 0xFFFF9F1C,
            backgroundColor = 0xFF231123,
            surfaceColor = 0xFF331832,
            cardColor = 0xFF422040,
            buttonColor = 0xFFFF6B6B,
            textColor = 0xFFFFF4EC,
            progressIndicatorColor = 0xFFFFBE0B,
            navigationColor = 0xFF2A1429,
            dialogColor = 0xFF3C1C3A,
            boardBackgroundStart = 0xFF2B102F,
            boardBackgroundEnd = 0xFF7B284F,
            tubeGlassColor = 0x26FFE5D9,
            tubeBorderColor = 0xAAFF9F1C,
            tubeHighlightColor = 0xFFFFBE0B,
            selectionIndicatorColor = 0xFFFFE66D,
            emptyTubeColor = 0x18FFE5D9,
            winEffectColors = listOf(0xFFFF6B6B, 0xFFFFBE0B, 0xFFFF9F1C, 0xFFF15BB5),
            ballColors = defaultBallColors
        ),
        // 7. Galaxy
        ThemePaletteTokens(
            id = "galaxy",
            name = "Galaxy",
            isDark = true,
            unlockCoins = 200,
            primaryColor = 0xFF9D4EDD,
            secondaryColor = 0xFF4CC9F0,
            accentColor = 0xFFF72585,
            backgroundColor = 0xFF0C081B,
            surfaceColor = 0xFF171033,
            cardColor = 0xFF21174A,
            buttonColor = 0xFF9D4EDD,
            textColor = 0xFFF5EEFF,
            progressIndicatorColor = 0xFF4CC9F0,
            navigationColor = 0xFF110B26,
            dialogColor = 0xFF1C1340,
            boardBackgroundStart = 0xFF0A0618,
            boardBackgroundEnd = 0xFF240B4C,
            tubeGlassColor = 0x24E0AAFF,
            tubeBorderColor = 0xAAC77DFF,
            tubeHighlightColor = 0xFF4CC9F0,
            selectionIndicatorColor = 0xFFF72585,
            emptyTubeColor = 0x18E0AAFF,
            winEffectColors = listOf(0xFF9D4EDD, 0xFF4CC9F0, 0xFFF72585, 0xFFFFBE0B),
            ballColors = defaultBallColors
        ),
        // 8. Midnight
        ThemePaletteTokens(
            id = "midnight",
            name = "Midnight",
            isDark = true,
            unlockCoins = 120,
            primaryColor = 0xFF60A5FA,
            secondaryColor = 0xFF818CF8,
            accentColor = 0xFF34D399,
            backgroundColor = 0xFF090D16,
            surfaceColor = 0xFF111827,
            cardColor = 0xFF1F2937,
            buttonColor = 0xFF3B82F6,
            textColor = 0xFFF9FAFB,
            progressIndicatorColor = 0xFF60A5FA,
            navigationColor = 0xFF0D131F,
            dialogColor = 0xFF1A2233,
            boardBackgroundStart = 0xFF090D16,
            boardBackgroundEnd = 0xFF1E293B,
            tubeGlassColor = 0x20FFFFFF,
            tubeBorderColor = 0x9994A3B8,
            tubeHighlightColor = 0xFF60A5FA,
            selectionIndicatorColor = 0xFF34D399,
            emptyTubeColor = 0x14FFFFFF,
            winEffectColors = listOf(0xFF60A5FA, 0xFF818CF8, 0xFF34D399, 0xFFFBBF24),
            ballColors = defaultBallColors
        ),
        // 9. Pastel
        ThemePaletteTokens(
            id = "pastel",
            name = "Pastel",
            isDark = false,
            unlockCoins = 140,
            primaryColor = 0xFF7C6CF0,
            secondaryColor = 0xFFF472B6,
            accentColor = 0xFF2DD4BF,
            backgroundColor = 0xFFF7F8FC,
            surfaceColor = 0xFFFFFFFF,
            cardColor = 0xFFEDEFFA,
            buttonColor = 0xFF7C6CF0,
            textColor = 0xFF1E2235,
            progressIndicatorColor = 0xFF7C6CF0,
            navigationColor = 0xFFF1F3FA,
            dialogColor = 0xFFFFFFFF,
            boardBackgroundStart = 0xFFEEF2FF,
            boardBackgroundEnd = 0xFFFCE7F3,
            tubeGlassColor = 0x77FFFFFF,
            tubeBorderColor = 0xFFA5B4FC,
            tubeHighlightColor = 0xFF7C6CF0,
            selectionIndicatorColor = 0xFFF472B6,
            emptyTubeColor = 0x55FFFFFF,
            winEffectColors = listOf(0xFF818CF8, 0xFFF472B6, 0xFF2DD4BF, 0xFFFBBF24),
            ballColors = listOf(
                0xFFFF8FA3, 0xFF74C0FC, 0xFFFFE066, 0xFF63E6BE, 0xFFB197FC,
                0xFFFFA94D, 0xFF66D9E8, 0xFFF783AC, 0xFFA9E34B, 0xFF96F2D7,
                0xFFFF6B6B, 0xFF91A7FF, 0xFFFFD8A8, 0xFFC0EB75
            )
        ),
        // 10. Gold
        ThemePaletteTokens(
            id = "gold",
            name = "Gold",
            isDark = true,
            unlockCoins = 250,
            primaryColor = 0xFFF5C451,
            secondaryColor = 0xFFFFE082,
            accentColor = 0xFFFF8F00,
            backgroundColor = 0xFF14110B,
            surfaceColor = 0xFF211C12,
            cardColor = 0xFF2D2618,
            buttonColor = 0xFFF5C451,
            textColor = 0xFFFFF8E7,
            progressIndicatorColor = 0xFFF5C451,
            navigationColor = 0xFF1A160E,
            dialogColor = 0xFF292215,
            boardBackgroundStart = 0xFF17120A,
            boardBackgroundEnd = 0xFF332611,
            tubeGlassColor = 0x26FFE082,
            tubeBorderColor = 0xCCF5C451,
            tubeHighlightColor = 0xFFFFE082,
            selectionIndicatorColor = 0xFFFF8F00,
            emptyTubeColor = 0x18F5C451,
            winEffectColors = listOf(0xFFF5C451, 0xFFFFE082, 0xFFFF8F00, 0xFFFFFFFF),
            ballColors = defaultBallColors
        ),
        // 11. Crystal
        ThemePaletteTokens(
            id = "crystal",
            name = "Crystal",
            isDark = false,
            unlockCoins = 220,
            primaryColor = 0xFF0284C7,
            secondaryColor = 0xFF06B6D4,
            accentColor = 0xFF6366F1,
            backgroundColor = 0xFFF0F9FF,
            surfaceColor = 0xFFFFFFFF,
            cardColor = 0xFFE0F2FE,
            buttonColor = 0xFF0284C7,
            textColor = 0xFF0F172A,
            progressIndicatorColor = 0xFF06B6D4,
            navigationColor = 0xFFE8F6FF,
            dialogColor = 0xFFFFFFFF,
            boardBackgroundStart = 0xFFE0F2FE,
            boardBackgroundEnd = 0xFFEDE9FE,
            tubeGlassColor = 0x77FFFFFF,
            tubeBorderColor = 0xAA38BDF8,
            tubeHighlightColor = 0xFF0284C7,
            selectionIndicatorColor = 0xFF6366F1,
            emptyTubeColor = 0x55FFFFFF,
            winEffectColors = listOf(0xFF0284C7, 0xFF06B6D4, 0xFF6366F1, 0xFFEC4899),
            ballColors = defaultBallColors
        ),
        // 12. Aurora
        ThemePaletteTokens(
            id = "aurora",
            name = "Aurora",
            isDark = true,
            unlockCoins = 280,
            primaryColor = 0xFF2CEAA3,
            secondaryColor = 0xFF7B61FF,
            accentColor = 0xFF00E5FF,
            backgroundColor = 0xFF07131D,
            surfaceColor = 0xFF0E2131,
            cardColor = 0xFF142D42,
            buttonColor = 0xFF2CEAA3,
            textColor = 0xFFECFEFF,
            progressIndicatorColor = 0xFF2CEAA3,
            navigationColor = 0xFF0A1A27,
            dialogColor = 0xFF12283B,
            boardBackgroundStart = 0xFF061522,
            boardBackgroundEnd = 0xFF133B46,
            tubeGlassColor = 0x24A7F3D0,
            tubeBorderColor = 0xAA2CEAA3,
            tubeHighlightColor = 0xFF00E5FF,
            selectionIndicatorColor = 0xFF7B61FF,
            emptyTubeColor = 0x162CEAA3,
            winEffectColors = listOf(0xFF2CEAA3, 0xFF00E5FF, 0xFF7B61FF, 0xFFF472B6),
            ballColors = defaultBallColors
        )
    )

    fun byId(id: String): ThemePaletteTokens = all.firstOrNull { it.id == id } ?: all.first()
}
