package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppPreferencesRepository
import com.example.system.PermissionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferencesRepository(context).current()
                if (!prefs.startOnBoot || !prefs.desiredActive) return@launch

                val perms = PermissionManager(context).snapshot()
                val notifHelper = AnyRotateNotificationHelper(context)
                if (!perms.canEnforceReversePortrait) {
                    notifHelper.postAlert(
                        title = "AnyRotate needs permission",
                        message = "Grant ${perms.missingRequiredLabels.joinToString(", ")} to restore ${prefs.selectedMode.displayName}.",
                    )
                    return@launch
                }

                val started = RotationForegroundService.startService(context, prefs.selectedMode)
                if (!started) {
                    notifHelper.postAlert(
                        title = "AnyRotate couldn't auto-start",
                        message = "Open AnyRotate to activate ${prefs.selectedMode.displayName}.",
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
