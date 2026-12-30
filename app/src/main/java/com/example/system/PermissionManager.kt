package com.example.system

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.model.PermissionId
import com.example.model.PermissionSnapshot

class PermissionManager(private val context: Context) {

    fun snapshot(): PermissionSnapshot = PermissionSnapshot(
        overlayGranted = hasOverlayPermission(),
        notificationsGranted = hasNotificationPermission(),
        writeSettingsGranted = hasWriteSettings(),
        batteryUnrestricted = isIgnoringBatteryOptimizations(),
    )

    fun hasOverlayPermission(): Boolean = Settings.canDrawOverlays(context)

    fun hasWriteSettings(): Boolean = Settings.System.canWrite(context)

    fun hasNotificationPermission(): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openOverlaySettings(): Boolean {
        val pkgIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val genericIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchFirstResolvable(pkgIntent, genericIntent)
    }

    fun openWriteSettings(): Boolean {
        val pkgIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val genericIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchFirstResolvable(pkgIntent, genericIntent)
    }

    fun openNotificationSettings(): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            appDetailsIntent()
        }
        return launchFirstResolvable(intent, appDetailsIntent())
    }

    @SuppressLint("BatteryLife")
    fun openBatteryOptimizationSettings(): Boolean {
        val directRequest = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val listSettings = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchFirstResolvable(directRequest, listSettings, appDetailsIntent())
    }

    fun openSettingsFor(id: PermissionId): Boolean = when (id) {
        PermissionId.OVERLAY -> openOverlaySettings()
        PermissionId.NOTIFICATIONS -> openNotificationSettings()
        PermissionId.WRITE_SETTINGS -> openWriteSettings()
        PermissionId.BATTERY_OPTIMIZATION -> openBatteryOptimizationSettings()
    }

    private fun appDetailsIntent(): Intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private fun launchFirstResolvable(vararg intents: Intent): Boolean {
        for (intent in intents) {
            try {
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return true
                }
            } catch (_: Throwable) {
                // Fall through
            }
        }
        return try {
            context.startActivity(appDetailsIntent())
            true
        } catch (_: Throwable) {
            false
        }
    }

    companion object {
        fun isVivoManufacturer(manufacturer: String?): Boolean {
            val normalized = manufacturer?.trim()?.lowercase().orEmpty()
            return normalized.contains("vivo") || normalized.contains("iqoo")
        }

        fun isVivoDevice(): Boolean = isVivoManufacturer(Build.MANUFACTURER)
    }
}
