package com.aistudio.nightpatrol

import android.app.Application
import com.aistudio.nightpatrol.di.AppContainer

/** Process entry point. Owns the single app-wide dependency graph. */
class NightPatrolApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
