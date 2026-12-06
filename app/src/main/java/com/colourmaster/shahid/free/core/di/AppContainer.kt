package com.colourmaster.shahid.free.core.di

import android.content.Context
import com.colourmaster.shahid.free.core.feedback.HapticManager
import com.colourmaster.shahid.free.core.feedback.SoundManager
import com.colourmaster.shahid.free.core.storage.datastore.SettingsDataStore
import com.colourmaster.shahid.free.core.update.AppUpdateManager
import com.colourmaster.shahid.free.core.storage.db.ColourMasterDatabase
import com.colourmaster.shahid.free.core.storage.repository.EconomyRepository
import com.colourmaster.shahid.free.core.storage.repository.GameRepository
import com.colourmaster.shahid.free.core.storage.repository.ThemeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: ColourMasterDatabase = ColourMasterDatabase.getInstance(context)
    val settingsDataStore: SettingsDataStore = SettingsDataStore(context)

    val gameRepository: GameRepository = GameRepository(database)
    val economyRepository: EconomyRepository = EconomyRepository(database)
    val themeRepository: ThemeRepository = ThemeRepository(database, settingsDataStore)

    val soundManager: SoundManager = SoundManager()
    val hapticManager: HapticManager = HapticManager(context)
    val updateManager: AppUpdateManager = AppUpdateManager(context)

    init {
        appScope.launch {
            gameRepository.ensureSeeded()
        }
        appScope.launch {
            settingsDataStore.settingsFlow.collectLatest { settings ->
                soundManager.updateSettings(settings)
                hapticManager.updateSettings(settings)
            }
        }
    }
}
