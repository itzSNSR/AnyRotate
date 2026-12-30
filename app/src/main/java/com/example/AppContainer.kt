package com.example

import android.content.Context
import com.example.data.AppPreferencesRepository
import com.example.service.AnyRotateNotificationHelper
import com.example.service.AppStateManager
import com.example.system.PermissionManager
import com.example.system.RotationManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val preferencesRepository: AppPreferencesRepository by lazy {
        AppPreferencesRepository(appContext)
    }
    val permissionManager: PermissionManager by lazy { PermissionManager(appContext) }
    val rotationManager: RotationManager by lazy { RotationManager(appContext) }
    val notificationHelper: AnyRotateNotificationHelper by lazy {
        AnyRotateNotificationHelper(appContext)
    }
    val appStateManager: AppStateManager by lazy {
        AppStateManager(permissionManager, rotationManager)
    }
}
