package com.colourmaster.shahid.free.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.features.customization.AnimationSettingsScreen
import com.colourmaster.shahid.free.features.customization.AppearanceSettingsScreen
import com.colourmaster.shahid.free.features.customization.AvatarCustomizationScreen
import com.colourmaster.shahid.free.features.customization.BackgroundCustomizationScreen
import com.colourmaster.shahid.free.features.customization.BallCustomizationScreen
import com.colourmaster.shahid.free.features.customization.ColorCustomizationScreen
import com.colourmaster.shahid.free.features.customization.CustomThemeManagementScreen
import com.colourmaster.shahid.free.features.customization.CustomThemeStudioScreen
import com.colourmaster.shahid.free.features.customization.ThemeCollectionScreen
import com.colourmaster.shahid.free.features.customization.ThemePreviewScreen
import com.colourmaster.shahid.free.features.customization.TubeCustomizationScreen
import com.colourmaster.shahid.free.features.economy.BoosterInventoryScreen
import com.colourmaster.shahid.free.features.economy.BoosterShopScreen
import com.colourmaster.shahid.free.features.economy.CoinWalletScreen
import com.colourmaster.shahid.free.features.economy.PurchaseInterfaceScreen
import com.colourmaster.shahid.free.features.economy.RewardCenterScreen
import com.colourmaster.shahid.free.features.economy.ThemeShopScreen
import com.colourmaster.shahid.free.features.gameplay.GameplayScreen
import com.colourmaster.shahid.free.features.home.ContinueGameScreen
import com.colourmaster.shahid.free.features.home.HomeScreen
import com.colourmaster.shahid.free.features.home.ModeSelectionScreen
import com.colourmaster.shahid.free.features.levels.LevelDetailsScreen
import com.colourmaster.shahid.free.features.levels.LevelMapScreen
import com.colourmaster.shahid.free.features.levels.LevelProgressionScreen
import com.colourmaster.shahid.free.features.onboarding.GameIntroScreen
import com.colourmaster.shahid.free.features.onboarding.OnboardingScreen
import com.colourmaster.shahid.free.features.onboarding.PermissionsScreen
import com.colourmaster.shahid.free.features.onboarding.SplashScreen
import com.colourmaster.shahid.free.features.onboarding.TutorialScreen
import com.colourmaster.shahid.free.features.progression.AchievementCenterScreen
import com.colourmaster.shahid.free.features.progression.DailyChallengeScreen
import com.colourmaster.shahid.free.features.progression.DailyRewardsScreen
import com.colourmaster.shahid.free.features.progression.GameHistoryScreen
import com.colourmaster.shahid.free.features.progression.LeaderboardScreen
import com.colourmaster.shahid.free.features.progression.PlayerStatisticsScreen
import com.colourmaster.shahid.free.features.progression.StreakTrackingScreen
import com.colourmaster.shahid.free.features.progression.WeeklyRewardsScreen
import com.colourmaster.shahid.free.features.settings.AboutScreen
import com.colourmaster.shahid.free.features.settings.AccessibilitySettingsScreen
import com.colourmaster.shahid.free.features.settings.AudioSettingsScreen
import com.colourmaster.shahid.free.features.settings.DataManagementScreen
import com.colourmaster.shahid.free.features.settings.GameplaySettingsScreen
import com.colourmaster.shahid.free.features.settings.GeneralSettingsScreen
import com.colourmaster.shahid.free.features.settings.HapticSettingsScreen
import com.colourmaster.shahid.free.features.settings.HelpSupportScreen
import com.colourmaster.shahid.free.features.settings.LanguageSettingsScreen
import com.colourmaster.shahid.free.features.settings.PrivacyPolicyScreen
import com.colourmaster.shahid.free.game.models.GameMode

@Composable
fun AppNavHost(
    container: AppContainer,
    settings: AppSettings
) {
    val navController = rememberNavController()
    val animDuration = if (settings.reducedMotion) 0 else 240

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            fadeIn(tween(animDuration)) + slideInHorizontally(tween(animDuration)) { it / 10 }
        },
        exitTransition = {
            fadeOut(tween(animDuration)) + slideOutHorizontally(tween(animDuration)) { -it / 10 }
        },
        popEnterTransition = {
            fadeIn(tween(animDuration)) + slideInHorizontally(tween(animDuration)) { -it / 10 }
        },
        popExitTransition = {
            fadeOut(tween(animDuration)) + slideOutHorizontally(tween(animDuration)) { it / 10 }
        }
    ) {
        // A. Startup & Onboarding
        composable(Screen.Splash.route) {
            SplashScreen(
                settingsDataStore = container.settingsDataStore,
                onFinished = { completed ->
                    val dest = if (completed) Screen.Home.route else Screen.Onboarding.route
                    navController.navigate(dest) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                settingsDataStore = container.settingsDataStore,
                onContinueToTutorial = {
                    navController.navigate(Screen.Tutorial.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSkipToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.GameIntro.route) {
            GameIntroScreen(
                onBack = { navController.popBackStack() },
                onStartTutorial = { navController.navigate(Screen.Tutorial.route) },
                onPlayNow = { navController.navigate(Screen.Gameplay.createRoute(GameMode.CLASSIC, 1, false)) }
            )
        }
        composable(Screen.Tutorial.route) {
            TutorialScreen(
                onBack = { navController.popBackStack() },
                onFinish = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.Permissions.route) {
            PermissionsScreen(onBack = { navController.popBackStack() })
        }

        // B. Main Application
        composable(Screen.Home.route) {
            HomeScreen(
                container = container,
                onPlayLevel = { mode, id, resume ->
                    navController.navigate(Screen.Gameplay.createRoute(mode, id, resume))
                },
                onOpenContinue = { navController.navigate(Screen.ContinueGame.route) },
                onOpenModes = { navController.navigate(Screen.ModeSelection.route) },
                onOpenLevelMap = { mode -> navController.navigate(Screen.LevelMap.createRoute(mode)) },
                onOpenDailyChallenge = { navController.navigate(Screen.DailyChallenge.route) },
                onOpenRewards = { navController.navigate(Screen.RewardCenter.route) },
                onOpenAchievements = { navController.navigate(Screen.AchievementCenter.route) },
                onOpenStats = { navController.navigate(Screen.PlayerStatistics.route) },
                onOpenCustomization = { navController.navigate(Screen.AppearanceSettings.route) },
                onOpenShop = { navController.navigate(Screen.BoosterShop.route) },
                onOpenSettings = { navController.navigate(Screen.GeneralSettings.route) },
                onOpenWallet = { navController.navigate(Screen.CoinWallet.route) },
                onOpenProgression = { navController.navigate(Screen.LevelProgression.route) },
                onOpenHistory = { navController.navigate(Screen.GameHistory.route) },
                onOpenStreak = { navController.navigate(Screen.StreakTracking.route) },
                onOpenLeaderboard = { navController.navigate(Screen.Leaderboard.route) },
                onOpenAvatar = { navController.navigate(Screen.AvatarCustomization.route) }
            )
        }
        composable(Screen.ModeSelection.route) {
            ModeSelectionScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenLevelMap = { mode -> navController.navigate(Screen.LevelMap.createRoute(mode)) },
                onOpenDailyChallenge = { navController.navigate(Screen.DailyChallenge.route) },
                onOpenWallet = { navController.navigate(Screen.CoinWallet.route) }
            )
        }
        composable(
            route = Screen.LevelMap.route,
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStack ->
            val mode = runCatching {
                GameMode.valueOf(backStack.arguments?.getString("mode") ?: GameMode.CLASSIC.name)
            }.getOrDefault(GameMode.CLASSIC)
            LevelMapScreen(
                container = container,
                mode = mode,
                onBack = { navController.popBackStack() },
                onSelectLevel = { m, id -> navController.navigate(Screen.LevelDetails.createRoute(m, id)) }
            )
        }
        composable(
            route = Screen.LevelDetails.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("levelId") { type = NavType.IntType }
            )
        ) { backStack ->
            val mode = runCatching {
                GameMode.valueOf(backStack.arguments?.getString("mode") ?: GameMode.CLASSIC.name)
            }.getOrDefault(GameMode.CLASSIC)
            val levelId = backStack.arguments?.getInt("levelId") ?: 1
            LevelDetailsScreen(
                container = container,
                mode = mode,
                levelId = levelId,
                onBack = { navController.popBackStack() },
                onPlay = { m, id -> navController.navigate(Screen.Gameplay.createRoute(m, id, false)) }
            )
        }
        composable(
            route = Screen.Gameplay.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("levelId") { type = NavType.IntType },
                navArgument("resumeSaved") { type = NavType.BoolType }
            )
        ) { backStack ->
            val mode = runCatching {
                GameMode.valueOf(backStack.arguments?.getString("mode") ?: GameMode.CLASSIC.name)
            }.getOrDefault(GameMode.CLASSIC)
            val levelId = backStack.arguments?.getInt("levelId") ?: 1
            val resumeSaved = backStack.arguments?.getBoolean("resumeSaved") ?: false
            GameplayScreen(
                container = container,
                mode = mode,
                levelId = levelId,
                resumeSaved = resumeSaved,
                onExitToHome = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onOpenShop = { navController.navigate(Screen.BoosterShop.route) },
                onOpenSettings = { navController.navigate(Screen.GeneralSettings.route) }
            )
        }
        composable(Screen.ContinueGame.route) {
            ContinueGameScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onResumeGame = { mode, id ->
                    navController.navigate(Screen.Gameplay.createRoute(mode, id, true))
                },
                onExploreModes = { navController.navigate(Screen.ModeSelection.route) }
            )
        }

        // C. Progression
        composable(Screen.LevelProgression.route) {
            LevelProgressionScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenLevelMap = { mode -> navController.navigate(Screen.LevelMap.createRoute(mode)) }
            )
        }
        composable(Screen.DailyChallenge.route) {
            DailyChallengeScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onPlayDaily = { navController.navigate(Screen.Gameplay.createRoute(GameMode.DAILY_CHALLENGE, 1, false)) }
            )
        }
        composable(Screen.DailyRewards.route) {
            DailyRewardsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.WeeklyRewards.route) {
            WeeklyRewardsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.AchievementCenter.route) {
            AchievementCenterScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.PlayerStatistics.route) {
            PlayerStatisticsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.GameHistory.route) {
            GameHistoryScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.StreakTracking.route) {
            StreakTrackingScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(container = container, onBack = { navController.popBackStack() })
        }

        // D. Customization
        composable(Screen.AppearanceSettings.route) {
            AppearanceSettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenStudio = { navController.navigate(Screen.CustomThemeStudio.createRoute()) },
                onOpenColorCustom = { navController.navigate(Screen.ColorCustomization.route) },
                onOpenBallSkins = { navController.navigate(Screen.BallCustomization.route) },
                onOpenTubeSkins = { navController.navigate(Screen.TubeCustomization.route) },
                onOpenBackgrounds = { navController.navigate(Screen.BackgroundCustomization.route) },
                onOpenAnimations = { navController.navigate(Screen.AnimationSettings.route) },
                onOpenThemeCollection = { navController.navigate(Screen.ThemeCollection.route) },
                onOpenCustomThemes = { navController.navigate(Screen.CustomThemeManagement.route) }
            )
        }
        composable(
            route = Screen.CustomThemeStudio.route,
            arguments = listOf(navArgument("themeId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStack ->
            CustomThemeStudioScreen(
                container = container,
                editThemeId = backStack.arguments?.getString("themeId"),
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ColorCustomization.route) {
            ColorCustomizationScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.BallCustomization.route) {
            BallCustomizationScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.TubeCustomization.route) {
            TubeCustomizationScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.BackgroundCustomization.route) {
            BackgroundCustomizationScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.AnimationSettings.route) {
            AnimationSettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.ThemeCollection.route) {
            ThemeCollectionScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onPreviewTheme = { id -> navController.navigate(Screen.ThemePreview.createRoute(id)) }
            )
        }
        composable(
            route = Screen.ThemePreview.route,
            arguments = listOf(navArgument("themeId") { type = NavType.StringType })
        ) { backStack ->
            ThemePreviewScreen(
                container = container,
                themeId = backStack.arguments?.getString("themeId") ?: "classic",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.CustomThemeManagement.route) {
            CustomThemeManagementScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onEditTheme = { id -> navController.navigate(Screen.CustomThemeStudio.createRoute(id)) },
                onCreateNew = { navController.navigate(Screen.CustomThemeStudio.createRoute()) }
            )
        }
        composable(Screen.AvatarCustomization.route) {
            AvatarCustomizationScreen(container = container, onBack = { navController.popBackStack() })
        }

        // E. Economy
        composable(Screen.CoinWallet.route) {
            CoinWalletScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenBoosterShop = { navController.navigate(Screen.BoosterShop.route) },
                onOpenThemeShop = { navController.navigate(Screen.ThemeShop.route) },
                onOpenPurchaseInfo = { navController.navigate(Screen.PurchaseInterface.route) }
            )
        }
        composable(Screen.BoosterInventory.route) {
            BoosterInventoryScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenBoosterShop = { navController.navigate(Screen.BoosterShop.route) }
            )
        }
        composable(Screen.BoosterShop.route) {
            BoosterShopScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenThemeShop = { navController.navigate(Screen.ThemeShop.route) },
                onOpenInventory = { navController.navigate(Screen.BoosterInventory.route) }
            )
        }
        composable(Screen.ThemeShop.route) {
            ThemeShopScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenBallSkins = { navController.navigate(Screen.BallCustomization.route) },
                onOpenTubeSkins = { navController.navigate(Screen.TubeCustomization.route) }
            )
        }
        composable(Screen.RewardCenter.route) {
            RewardCenterScreen(
                onBack = { navController.popBackStack() },
                onOpenDailyRewards = { navController.navigate(Screen.DailyRewards.route) },
                onOpenWeeklyRewards = { navController.navigate(Screen.WeeklyRewards.route) },
                onOpenAchievements = { navController.navigate(Screen.AchievementCenter.route) },
                onOpenDailyChallenge = { navController.navigate(Screen.DailyChallenge.route) }
            )
        }
        composable(Screen.PurchaseInterface.route) {
            PurchaseInterfaceScreen(onBack = { navController.popBackStack() })
        }

        // F. Settings & Info (Central Feature Hub)
        composable(Screen.GeneralSettings.route) {
            GeneralSettingsScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenModes = { navController.navigate(Screen.ModeSelection.route) },
                onOpenLevelMap = { navController.navigate(Screen.LevelMap.createRoute(GameMode.CLASSIC)) },
                onOpenDailyPuzzle = { navController.navigate(Screen.DailyChallenge.route) },
                onOpenProgression = { navController.navigate(Screen.LevelProgression.route) },
                onOpenHistory = { navController.navigate(Screen.GameHistory.route) },
                onOpenRewards = { navController.navigate(Screen.RewardCenter.route) },
                onOpenShop = { navController.navigate(Screen.BoosterShop.route) },
                onOpenWallet = { navController.navigate(Screen.CoinWallet.route) },
                onOpenAppearance = { navController.navigate(Screen.AppearanceSettings.route) },
                onOpenColorCustom = { navController.navigate(Screen.ColorCustomization.route) },
                onOpenTubeCustom = { navController.navigate(Screen.TubeCustomization.route) },
                onOpenBgCustom = { navController.navigate(Screen.BackgroundCustomization.route) },
                onOpenAvatar = { navController.navigate(Screen.AvatarCustomization.route) },
                onOpenAchievements = { navController.navigate(Screen.AchievementCenter.route) },
                onOpenStats = { navController.navigate(Screen.PlayerStatistics.route) },
                onOpenStreaks = { navController.navigate(Screen.StreakTracking.route) },
                onOpenLeaderboard = { navController.navigate(Screen.Leaderboard.route) },
                onOpenAudio = { navController.navigate(Screen.AudioSettings.route) },
                onOpenHaptics = { navController.navigate(Screen.HapticSettings.route) },
                onOpenGameplay = { navController.navigate(Screen.GameplaySettings.route) },
                onOpenAnimations = { navController.navigate(Screen.AnimationSettings.route) },
                onOpenAccessibility = { navController.navigate(Screen.AccessibilitySettings.route) },
                onOpenLanguage = { navController.navigate(Screen.LanguageSettings.route) },
                onOpenData = { navController.navigate(Screen.DataManagement.route) },
                onOpenPrivacy = { navController.navigate(Screen.PrivacyPolicy.route) },
                onOpenHelp = { navController.navigate(Screen.HelpSupport.route) },
                onOpenAbout = { navController.navigate(Screen.About.route) }
            )
        }
        composable(Screen.AudioSettings.route) {
            AudioSettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.HapticSettings.route) {
            HapticSettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.GameplaySettings.route) {
            GameplaySettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.LanguageSettings.route) {
            LanguageSettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.AccessibilitySettings.route) {
            AccessibilitySettingsScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.DataManagement.route) {
            DataManagementScreen(container = container, onBack = { navController.popBackStack() })
        }
        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.HelpSupport.route) {
            HelpSupportScreen(
                onBack = { navController.popBackStack() },
                onOpenTutorial = { navController.navigate(Screen.Tutorial.route) }
            )
        }
        composable(Screen.About.route) {
            AboutScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenPermissions = { navController.navigate(Screen.Permissions.route) }
            )
        }
    }
}
