package com.himnario.iglesia

import android.app.Application
import com.himnario.iglesia.di.AppContainer

class HimnarioApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
