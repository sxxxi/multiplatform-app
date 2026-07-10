package dev.sxxxi.multiplatform

import android.app.Application
import dev.sxxxi.multiplatform.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class MyApplication : Application() {
    override fun onCreate() {
        initKoin {
            androidContext(this@MyApplication)
            androidLogger(Level.DEBUG)
        }
        super.onCreate()
    }
}
