package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.model.RotationMode

class RotationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            AnyRotateNotificationHelper.ACTION_NOTIF_SET_MODE -> {
                val modeName = intent.getStringExtra(AnyRotateNotificationHelper.EXTRA_MODE)
                val mode = RotationMode.fromStored(modeName)
                RotationForegroundService.setMode(context, mode)
            }
            AnyRotateNotificationHelper.ACTION_NOTIF_DEACTIVATE -> {
                RotationForegroundService.stopService(context)
            }
            AnyRotateNotificationHelper.ACTION_NOTIF_DISMISSED -> {
                // Re-pin notification immediately if user swiped it away while service is active
                RotationForegroundService.repostNotificationIfActive(context)
            }
        }
    }
}
