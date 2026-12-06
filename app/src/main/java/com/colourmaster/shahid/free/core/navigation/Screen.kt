package com.colourmaster.shahid.free.core.navigation

import com.colourmaster.shahid.free.game.models.GameMode

sealed class Screen(val route: String) {
    // A. Startup & Onboarding
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object GameIntro : Screen("game_intro")
    data object Tutorial : Screen("tutorial")
    data object Permissions : Screen("permissions")

    // B. Main Application
    data object Home : Screen("home")
    data object ModeSelection : Screen("mode_selection")
    data object LevelMap : Screen("level_map/{mode}") {
        fun createRoute(mode: GameMode = GameMode.CLASSIC) = "level_map/${mode.name}"
    }
    data object LevelDetails : Screen("level_details/{mode}/{levelId}") {
        fun createRoute(mode: GameMode, levelId: Int) = "level_details/${mode.name}/$levelId"
    }
    data object Gameplay : Screen("gameplay/{mode}/{levelId}/{resumeSaved}") {
        fun createRoute(mode: GameMode, levelId: Int, resumeSaved: Boolean = false) =
            "gameplay/${mode.name}/$levelId/$resumeSaved"
    }
    data object Pause : Screen("pause")
    data object LevelCompleted : Screen("level_completed")
    data object LevelFailed : Screen("level_failed")
    data object ContinueGame : Screen("continue_game")

    // C. Game Progression
    data object LevelProgression : Screen("level_progression")
    data object DailyChallenge : Screen("daily_challenge")
    data object DailyRewards : Screen("daily_rewards")
    data object WeeklyRewards : Screen("weekly_rewards")
    data object AchievementCenter : Screen("achievement_center")
    data object PlayerStatistics : Screen("player_statistics")
    data object GameHistory : Screen("game_history")
    data object StreakTracking : Screen("streak_tracking")
    data object Leaderboard : Screen("leaderboard")

    // D. Customization
    data object AppearanceSettings : Screen("appearance_settings")
    data object CustomThemeStudio : Screen("custom_theme_studio?themeId={themeId}") {
        fun createRoute(themeId: String? = null) =
            if (themeId != null) "custom_theme_studio?themeId=$themeId" else "custom_theme_studio"
    }
    data object ColorCustomization : Screen("color_customization")
    data object BallCustomization : Screen("ball_customization")
    data object TubeCustomization : Screen("tube_customization")
    data object BackgroundCustomization : Screen("background_customization")
    data object AnimationSettings : Screen("animation_settings")
    data object ThemeCollection : Screen("theme_collection")
    data object ThemePreview : Screen("theme_preview/{themeId}") {
        fun createRoute(themeId: String) = "theme_preview/$themeId"
    }
    data object CustomThemeManagement : Screen("custom_theme_management")
    data object AvatarCustomization : Screen("avatar_customization")

    // E. Economy
    data object CoinWallet : Screen("coin_wallet")
    data object BoosterInventory : Screen("booster_inventory")
    data object BoosterShop : Screen("booster_shop")
    data object ThemeShop : Screen("theme_shop")
    data object RewardCenter : Screen("reward_center")
    data object PurchaseInterface : Screen("purchase_interface")

    // F. Settings & Information
    data object GeneralSettings : Screen("general_settings")
    data object AudioSettings : Screen("audio_settings")
    data object HapticSettings : Screen("haptic_settings")
    data object GameplaySettings : Screen("gameplay_settings")
    data object LanguageSettings : Screen("language_settings")
    data object AccessibilitySettings : Screen("accessibility_settings")
    data object DataManagement : Screen("data_management")
    data object PrivacyPolicy : Screen("privacy_policy")
    data object HelpSupport : Screen("help_support")
    data object About : Screen("about")
}
