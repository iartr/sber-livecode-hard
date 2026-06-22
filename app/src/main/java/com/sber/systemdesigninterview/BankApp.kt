package com.sber.systemdesigninterview

import android.app.Application
import androidx.work.Configuration
import com.sber.systemdesigninterview.di.AppComponent
import com.sber.systemdesigninterview.di.DaggerAppComponent

class BankApp : Application(), Configuration.Provider {

    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory().create(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(appComponent.workerFactory())
            .build()
}
