package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.RotationMode

class AnyRotateNotificationHelper(private val context: Context) {

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val serviceChannel = NotificationChannel(
                CHANNEL_SERVICE_ID,
                context.getString(R.string.notification_channel_service_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.notification_channel_service_desc)
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS_ID,
                context.getString(R.string.notification_channel_alerts_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_alerts_desc)
                setShowBadge(true)
            }

            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(alertsChannel)
        }
    }

    fun buildActiveNotification(selectedMode: RotationMode): Notification {
        ensureChannels()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            REQ_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val collapsedViews = createControlsRemoteViews(
            layoutRes = R.layout.notification_rotation_controls,
            selectedMode = selectedMode,
            expanded = false,
        )

        val expandedViews = createControlsRemoteViews(
            layoutRes = R.layout.notification_rotation_controls_expanded,
            selectedMode = selectedMode,
            expanded = true,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_SERVICE_ID)
            .setSmallIcon(R.drawable.ic_stat_anyrotate)
            .setContentTitle(context.getString(R.string.notif_title_active))
            .setContentText(selectedMode.displayName)
            .setColor(COLOR_ACTIVE_GREEN)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPendingIntent)
            .setDeleteIntent(dismissedPendingIntent())
            .build()
        notification.flags = notification.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT
        return notification
    }

    fun updateActiveNotification(selectedMode: RotationMode) {
        val notification = buildActiveNotification(selectedMode)
        try {
            NotificationManagerCompat.from(context).notify(SERVICE_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked; handled in service reconciliation
        }
    }

    fun cancelActiveNotification() {
        try {
            NotificationManagerCompat.from(context).cancel(SERVICE_NOTIFICATION_ID)
        } catch (_: SecurityException) {
            // Safe no-op if notification permission was revoked
        }
    }

    private fun createControlsRemoteViews(
        layoutRes: Int,
        selectedMode: RotationMode,
        expanded: Boolean,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, layoutRes)

        val activeFg = ContextCompat.getColor(context, R.color.notif_active_fg)
        val inactiveFg = ContextCompat.getColor(context, R.color.notif_btn_inactive_fg)

        views.setOnClickPendingIntent(R.id.notif_btn_deactivate, deactivatePendingIntent())
        if (expanded) {
            views.setTextViewText(R.id.notif_status_text, selectedMode.displayName)
        }

        val buttonSpecs = listOf(
            Triple(RotationMode.AUTO, R.id.notif_btn_auto, Pair(R.id.notif_icon_auto, R.id.notif_label_auto)),
            Triple(RotationMode.PORTRAIT, R.id.notif_btn_portrait, Pair(R.id.notif_icon_portrait, R.id.notif_label_portrait)),
            Triple(RotationMode.REVERSE_PORTRAIT, R.id.notif_btn_rev_portrait, Pair(R.id.notif_icon_rev_portrait, R.id.notif_label_rev_portrait)),
            Triple(RotationMode.LANDSCAPE, R.id.notif_btn_landscape, Pair(R.id.notif_icon_landscape, R.id.notif_label_landscape)),
            Triple(RotationMode.REVERSE_LANDSCAPE, R.id.notif_btn_rev_landscape, Pair(R.id.notif_icon_rev_landscape, R.id.notif_label_rev_landscape)),
        )

        buttonSpecs.forEach { (mode, containerId, childIds) ->
            val (iconId, labelId) = childIds
            val isSelected = mode == selectedMode
            views.setInt(
                containerId,
                "setBackgroundResource",
                if (isSelected) R.drawable.bg_notif_btn_active else R.drawable.bg_notif_btn_inactive,
            )
            views.setInt(iconId, "setColorFilter", if (isSelected) activeFg else inactiveFg)
            views.setTextColor(labelId, if (isSelected) activeFg else inactiveFg)
            views.setOnClickPendingIntent(containerId, modePendingIntent(mode))
        }

        return views
    }

    private fun modePendingIntent(mode: RotationMode): PendingIntent {
        val intent = Intent(context, RotationActionReceiver::class.java).apply {
            action = ACTION_NOTIF_SET_MODE
            putExtra(EXTRA_MODE, mode.name)
            setPackage(context.packageName)
        }
        val reqCode = REQ_MODE_BASE + mode.ordinal
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun deactivatePendingIntent(): PendingIntent {
        val intent = Intent(context, RotationActionReceiver::class.java).apply {
            action = ACTION_NOTIF_DEACTIVATE
            setPackage(context.packageName)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_DEACTIVATE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun dismissedPendingIntent(): PendingIntent {
        val intent = Intent(context, RotationActionReceiver::class.java).apply {
            action = ACTION_NOTIF_DISMISSED
            setPackage(context.packageName)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_DISMISSED,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun postAlert(title: String, message: String) {
        ensureChannels()
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            REQ_ALERT_OPEN,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS_ID)
            .setSmallIcon(R.drawable.ic_stat_anyrotate)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openPendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(ALERT_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Ignored when notification permission is denied
        }
    }

    companion object {
        const val CHANNEL_SERVICE_ID = "anyrotate_service"
        const val CHANNEL_ALERTS_ID = "anyrotate_alerts"
        const val SERVICE_NOTIFICATION_ID = 1001
        const val ALERT_NOTIFICATION_ID = 2001

        const val ACTION_NOTIF_DEACTIVATE = "com.example.action.DEACTIVATE"
        const val ACTION_NOTIF_SET_MODE = "com.example.action.SET_MODE"
        const val ACTION_NOTIF_DISMISSED = "com.example.action.NOTIF_DISMISSED"
        const val EXTRA_MODE = "extra_mode"

        private val COLOR_ACTIVE_GREEN = Color.parseColor("#178E4A")
        private const val REQ_OPEN_APP = 101
        private const val REQ_DEACTIVATE = 102
        private const val REQ_ALERT_OPEN = 103
        private const val REQ_DISMISSED = 104
        private const val REQ_MODE_BASE = 200
    }
}
