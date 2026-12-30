package com.example

import android.app.Application
import com.example.model.RotationMode

class AnyRotateApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notificationHelper.ensureChannels()
        container.appStateManager.reconcile(
            desiredActive = false,
            mode = RotationMode.REVERSE_PORTRAIT,
        )
    }
}
