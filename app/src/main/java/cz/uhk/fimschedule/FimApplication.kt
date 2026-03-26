package cz.uhk.fimschedule

import android.app.Application
import cz.uhk.fimschedule.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class FimApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@FimApplication)
            modules(appModule)
        }
    }
}
