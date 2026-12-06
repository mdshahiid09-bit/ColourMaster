package com.colourmaster.shahid.free

import android.app.Application
import com.colourmaster.shahid.free.core.di.AppContainer

class ColourMasterApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
