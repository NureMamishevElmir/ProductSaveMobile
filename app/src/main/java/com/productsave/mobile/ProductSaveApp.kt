package com.productsave.mobile

import android.app.Application
import androidx.work.Configuration
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.notifications.AlertNotifier
import com.productsave.mobile.notifications.AlertWorkScheduler

class ProductSaveApp : Application(), Configuration.Provider {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AlertNotifier.ensureChannel(this)
        AlertWorkScheduler.schedule(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
