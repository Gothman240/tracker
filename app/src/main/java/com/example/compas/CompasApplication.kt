package com.example.compas

import android.app.Application
import com.example.compas.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CompasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CompasApplication)
            modules(appModule)
        }
    }
}
