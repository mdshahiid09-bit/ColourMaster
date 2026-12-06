package com.colourmaster.shahid.free.core.storage.repository

import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.core.storage.datastore.SettingsDataStore
import com.colourmaster.shahid.free.core.storage.db.ColourMasterDatabase
import com.colourmaster.shahid.free.core.storage.db.CustomThemeEntity
import com.colourmaster.shahid.free.features.customization.PredefinedThemes
import com.colourmaster.shahid.free.features.customization.ThemePaletteTokens
import com.colourmaster.shahid.free.features.customization.ThemeValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class ThemeRepository(
    private val db: ColourMasterDatabase,
    private val settingsDataStore: SettingsDataStore
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    fun observeCustomThemes(): Flow<List<ThemePaletteTokens>> =
        db.customThemeDao().observeAll().map { entities ->
            entities.mapNotNull { entity ->
                runCatching { json.decodeFromString<ThemePaletteTokens>(entity.tokensJson) }.getOrNull()
            }
        }

    fun observeActiveTheme(): Flow<ThemePaletteTokens> =
        combine(
            settingsDataStore.settingsFlow,
            observeCustomThemes()
        ) { settings: AppSettings, customThemes: List<ThemePaletteTokens> ->
            val base = customThemes.firstOrNull { it.id == settings.selectedThemeId }
                ?: PredefinedThemes.byId(settings.selectedThemeId)
            applyAccessibilityOverrides(base, settings)
        }

    suspend fun saveCustomTheme(tokens: ThemePaletteTokens): ThemePaletteTokens {
        val now = System.currentTimeMillis()
        val id = tokens.id.ifBlank { "custom_${UUID.randomUUID().toString().take(8)}" }
        val finalTokens = tokens.copy(id = id, unlockCoins = 0)
        val existing = db.customThemeDao().getById(id)
        db.customThemeDao().upsert(
            CustomThemeEntity(
                id = id,
                name = finalTokens.name,
                tokensJson = json.encodeToString(finalTokens),
                createdAtMillis = existing?.createdAtMillis ?: now,
                updatedAtMillis = now
            )
        )
        return finalTokens
    }

    suspend fun renameCustomTheme(id: String, newName: String): Boolean {
        if (newName.isBlank()) return false
        val entity = db.customThemeDao().getById(id) ?: return false
        val parsed = runCatching { json.decodeFromString<ThemePaletteTokens>(entity.tokensJson) }.getOrNull()
            ?: return false
        val updated = parsed.copy(name = newName.trim())
        db.customThemeDao().upsert(
            entity.copy(
                name = updated.name,
                tokensJson = json.encodeToString(updated),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun deleteCustomTheme(id: String) {
        db.customThemeDao().deleteById(id)
    }

    suspend fun clearCustomThemes() {
        db.customThemeDao().clearAll()
    }

    fun exportThemeJson(tokens: ThemePaletteTokens): String {
        return json.encodeToString(tokens)
    }

    suspend fun importThemeJson(jsonString: String): Result<ThemePaletteTokens> {
        val parsedResult = ThemeValidation.validateAndParseJson(jsonString)
        return parsedResult.map { parsed ->
            val saved = saveCustomTheme(
                parsed.copy(
                    id = "custom_${UUID.randomUUID().toString().take(8)}",
                    unlockCoins = 0
                )
            )
            saved
        }
    }

    private fun applyAccessibilityOverrides(
        base: ThemePaletteTokens,
        settings: AppSettings
    ): ThemePaletteTokens {
        var result = base
        if (settings.colorBlindPalette || settings.distinguishableBallColors) {
            result = result.copy(ballColors = PredefinedThemes.colorBlindBallColors)
        }
        if (settings.highContrast) {
            result = if (result.isDark) {
                result.copy(
                    backgroundColor = 0xFF000000,
                    surfaceColor = 0xFF0D0D14,
                    cardColor = 0xFF141420,
                    textColor = 0xFFFFFFFF,
                    tubeBorderColor = 0xFFFFFFFF
                )
            } else {
                result.copy(
                    backgroundColor = 0xFFFFFFFF,
                    surfaceColor = 0xFFF8FAFC,
                    cardColor = 0xFFE2E8F0,
                    textColor = 0xFF000000,
                    tubeBorderColor = 0xFF0F172A
                )
            }
        }
        return result
    }
}
