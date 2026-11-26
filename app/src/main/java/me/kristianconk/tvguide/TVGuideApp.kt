package me.kristianconk.tvguide

import android.app.Application
import me.kristianconk.tvguide.di.applicationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TVGuideApp: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TVGuideApp)
            modules(applicationModule)
        }
    }
}