package com.roamrr

import android.app.Application

class RoamrrApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer.fromBuildConfig()
    }
}
