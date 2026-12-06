package com.colourmaster.shahid.free.core.storage.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.colourmaster.shahid.free.features.customization.BallSkin
import com.colourmaster.shahid.free.features.customization.TubeSkin
import com.colourmaster.shahid.free.game.models.GameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "colour_master_settings")

@Serializable
data class AppSettings(
    // Player Profile
    val playerName: String = "Player",
    val playerAvatarIndex: Int = 0,
    // Onboarding
    val hasCompletedOnboarding: Boolean = false,
    // General
    val languageCode: String = "en",
    val selectedThemeId: String = "classic",
    val defaultGameMode: GameMode = GameMode.CLASSIC,
    val confirmRestart: Boolean = true,
    val confirmExit: Boolean = true,
    // Audio
    val musicEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val musicVolume: Float = 0.6f,
    val effectsVolume: Float = 0.85f,
    // Haptics
    val vibrationEnabled: Boolean = true,
    val hapticIntensity: Float = 0.8f,
    val distinctSuccessErrorHaptics: Boolean = true,
    // Gameplay
    val tapToMoveEnabled: Boolean = true,
    val dragAndDropEnabled: Boolean = true,
    val leftHandedMode: Boolean = false,
    val showValidDestinations: Boolean = true,
    val autoSelectMatchingDestination: Boolean = false,
    val showMoveCounter: Boolean = true,
    val showTimer: Boolean = true,
    val undoConfirmation: Boolean = false,
    // Accessibility
    val highContrast: Boolean = false,
    val largerText: Boolean = false,
    val reducedMotion: Boolean = false,
    val distinguishableBallColors: Boolean = false,
    val ballPatternsEnabled: Boolean = false,
    val colorBlindPalette: Boolean = false,
    // Appearance & Animations
    val selectedBallSkin: BallSkin = BallSkin.GLOSSY,
    val selectedTubeSkin: TubeSkin = TubeSkin.CLASSIC_GLASS,
    val animationSpeedMultiplier: Float = 1.0f,
    val animationIntensity: Float = 1.0f,
    val particleEffectsEnabled: Boolean = true,
    val backgroundEffectsEnabled: Boolean = true,
    val lowEffectsMode: Boolean = false
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_AVATAR_INDEX = intPreferencesKey("player_avatar_index")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val DEFAULT_GAME_MODE = stringPreferencesKey("default_game_mode")
        val CONFIRM_RESTART = booleanPreferencesKey("confirm_restart")
        val CONFIRM_EXIT = booleanPreferencesKey("confirm_exit")

        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val EFFECTS_VOLUME = floatPreferencesKey("effects_volume")

        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HAPTIC_INTENSITY = floatPreferencesKey("haptic_intensity")
        val DISTINCT_HAPTICS = booleanPreferencesKey("distinct_haptics")

        val TAP_TO_MOVE = booleanPreferencesKey("tap_to_move")
        val DRAG_AND_DROP = booleanPreferencesKey("drag_and_drop")
        val LEFT_HANDED_MODE = booleanPreferencesKey("left_handed_mode")
        val SHOW_VALID_DESTINATIONS = booleanPreferencesKey("show_valid_destinations")
        val AUTO_SELECT_MATCHING = booleanPreferencesKey("auto_select_matching")
        val SHOW_MOVE_COUNTER = booleanPreferencesKey("show_move_counter")
        val SHOW_TIMER = booleanPreferencesKey("show_timer")
        val UNDO_CONFIRMATION = booleanPreferencesKey("undo_confirmation")

        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGER_TEXT = booleanPreferencesKey("larger_text")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val DISTINGUISHABLE_COLORS = booleanPreferencesKey("distinguishable_colors")
        val BALL_PATTERNS = booleanPreferencesKey("ball_patterns")
        val COLOR_BLIND_PALETTE = booleanPreferencesKey("color_blind_palette")

        val SELECTED_BALL_SKIN = stringPreferencesKey("selected_ball_skin")
        val SELECTED_TUBE_SKIN = stringPreferencesKey("selected_tube_skin")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val ANIMATION_INTENSITY = floatPreferencesKey("animation_intensity")
        val PARTICLE_EFFECTS = booleanPreferencesKey("particle_effects")
        val BACKGROUND_EFFECTS = booleanPreferencesKey("background_effects")
        val LOW_EFFECTS_MODE = booleanPreferencesKey("low_effects_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            playerName = prefs[Keys.PLAYER_NAME] ?: "Player",
            playerAvatarIndex = prefs[Keys.PLAYER_AVATAR_INDEX] ?: 0,
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            selectedThemeId = prefs[Keys.SELECTED_THEME_ID] ?: "classic",
            defaultGameMode = prefs[Keys.DEFAULT_GAME_MODE]?.let {
                runCatching { GameMode.valueOf(it) }.getOrNull()
            } ?: GameMode.CLASSIC,
            confirmRestart = prefs[Keys.CONFIRM_RESTART] ?: true,
            confirmExit = prefs[Keys.CONFIRM_EXIT] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.6f,
            effectsVolume = prefs[Keys.EFFECTS_VOLUME] ?: 0.85f,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            hapticIntensity = prefs[Keys.HAPTIC_INTENSITY] ?: 0.8f,
            distinctSuccessErrorHaptics = prefs[Keys.DISTINCT_HAPTICS] ?: true,
            tapToMoveEnabled = prefs[Keys.TAP_TO_MOVE] ?: true,
            dragAndDropEnabled = prefs[Keys.DRAG_AND_DROP] ?: true,
            leftHandedMode = prefs[Keys.LEFT_HANDED_MODE] ?: false,
            showValidDestinations = prefs[Keys.SHOW_VALID_DESTINATIONS] ?: true,
            autoSelectMatchingDestination = prefs[Keys.AUTO_SELECT_MATCHING] ?: false,
            showMoveCounter = prefs[Keys.SHOW_MOVE_COUNTER] ?: true,
            showTimer = prefs[Keys.SHOW_TIMER] ?: true,
            undoConfirmation = prefs[Keys.UNDO_CONFIRMATION] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            largerText = prefs[Keys.LARGER_TEXT] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            distinguishableBallColors = prefs[Keys.DISTINGUISHABLE_COLORS] ?: false,
            ballPatternsEnabled = prefs[Keys.BALL_PATTERNS] ?: false,
            colorBlindPalette = prefs[Keys.COLOR_BLIND_PALETTE] ?: false,
            selectedBallSkin = prefs[Keys.SELECTED_BALL_SKIN]?.let {
                runCatching { BallSkin.valueOf(it) }.getOrNull()
            } ?: BallSkin.GLOSSY,
            selectedTubeSkin = prefs[Keys.SELECTED_TUBE_SKIN]?.let {
                runCatching { TubeSkin.valueOf(it) }.getOrNull()
            } ?: TubeSkin.CLASSIC_GLASS,
            animationSpeedMultiplier = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY] ?: 1.0f,
            particleEffectsEnabled = prefs[Keys.PARTICLE_EFFECTS] ?: true,
            backgroundEffectsEnabled = prefs[Keys.BACKGROUND_EFFECTS] ?: true,
            lowEffectsMode = prefs[Keys.LOW_EFFECTS_MODE] ?: false
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = settingsFlow.first()
        val updated = transform(current)
        saveFullSettings(updated)
    }

    suspend fun saveFullSettings(s: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = s.playerName.ifBlank { "Player" }.take(24)
            prefs[Keys.PLAYER_AVATAR_INDEX] = s.playerAvatarIndex.coerceIn(0, 7)
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = s.hasCompletedOnboarding
            prefs.remove(Keys.ONBOARDING_COMPLETED)
            prefs[Keys.LANGUAGE_CODE] = s.languageCode
            prefs[Keys.SELECTED_THEME_ID] = s.selectedThemeId
            prefs[Keys.DEFAULT_GAME_MODE] = s.defaultGameMode.name
            prefs[Keys.CONFIRM_RESTART] = s.confirmRestart
            prefs[Keys.CONFIRM_EXIT] = s.confirmExit
            prefs[Keys.MUSIC_ENABLED] = s.musicEnabled
            prefs[Keys.SOUND_EFFECTS_ENABLED] = s.soundEffectsEnabled
            prefs[Keys.MUSIC_VOLUME] = s.musicVolume.coerceIn(0f, 1f)
            prefs[Keys.EFFECTS_VOLUME] = s.effectsVolume.coerceIn(0f, 1f)
            prefs[Keys.VIBRATION_ENABLED] = s.vibrationEnabled
            prefs[Keys.HAPTIC_INTENSITY] = s.hapticIntensity.coerceIn(0f, 1f)
            prefs[Keys.DISTINCT_HAPTICS] = s.distinctSuccessErrorHaptics
            prefs[Keys.TAP_TO_MOVE] = s.tapToMoveEnabled
            prefs[Keys.DRAG_AND_DROP] = s.dragAndDropEnabled
            prefs[Keys.LEFT_HANDED_MODE] = s.leftHandedMode
            prefs[Keys.SHOW_VALID_DESTINATIONS] = s.showValidDestinations
            prefs[Keys.AUTO_SELECT_MATCHING] = s.autoSelectMatchingDestination
            prefs[Keys.SHOW_MOVE_COUNTER] = s.showMoveCounter
            prefs[Keys.SHOW_TIMER] = s.showTimer
            prefs[Keys.UNDO_CONFIRMATION] = s.undoConfirmation
            prefs[Keys.HIGH_CONTRAST] = s.highContrast
            prefs[Keys.LARGER_TEXT] = s.largerText
            prefs[Keys.REDUCED_MOTION] = s.reducedMotion
            prefs[Keys.DISTINGUISHABLE_COLORS] = s.distinguishableBallColors
            prefs[Keys.BALL_PATTERNS] = s.ballPatternsEnabled
            prefs[Keys.COLOR_BLIND_PALETTE] = s.colorBlindPalette
            prefs[Keys.SELECTED_BALL_SKIN] = s.selectedBallSkin.name
            prefs[Keys.SELECTED_TUBE_SKIN] = s.selectedTubeSkin.name
            prefs[Keys.ANIMATION_SPEED] = s.animationSpeedMultiplier.coerceIn(0.5f, 2.0f)
            prefs[Keys.ANIMATION_INTENSITY] = s.animationIntensity.coerceIn(0.3f, 1.5f)
            prefs[Keys.PARTICLE_EFFECTS] = s.particleEffectsEnabled
            prefs[Keys.BACKGROUND_EFFECTS] = s.backgroundEffectsEnabled
            prefs[Keys.LOW_EFFECTS_MODE] = s.lowEffectsMode
        }
    }

    suspend fun readHasCompletedOnboarding(): Boolean {
        val prefs = context.dataStore.data.first()
        val completed = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: prefs[Keys.ONBOARDING_COMPLETED] ?: false
        // Migrate legacy key cleanly if present
        if (prefs[Keys.HAS_COMPLETED_ONBOARDING] == null && prefs[Keys.ONBOARDING_COMPLETED] == true) {
            context.dataStore.edit { mutablePrefs ->
                mutablePrefs[Keys.HAS_COMPLETED_ONBOARDING] = true
                mutablePrefs.remove(Keys.ONBOARDING_COMPLETED)
            }
        }
        return completed
    }

    suspend fun markOnboardingCompleted() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = true
            prefs.remove(Keys.ONBOARDING_COMPLETED)
        }
    }

    suspend fun resetOnboardingForReplay() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = false
            prefs.remove(Keys.ONBOARDING_COMPLETED)
        }
    }

    suspend fun resetSettings(keepOnboarding: Boolean = true) {
        val currentOnboarding = if (keepOnboarding) readHasCompletedOnboarding() else false
        saveFullSettings(AppSettings(hasCompletedOnboarding = currentOnboarding))
    }

    suspend fun exportJson(): String {
        val current = settingsFlow.first()
        return Json { prettyPrint = true }.encodeToString(current)
    }

    suspend fun importJson(jsonString: String): Result<Unit> {
        return runCatching {
            val json = Json { ignoreUnknownKeys = true }
            val parsed = json.decodeFromString<AppSettings>(jsonString)
            saveFullSettings(parsed)
        }
    }
}
