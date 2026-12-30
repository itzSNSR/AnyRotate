package com.example.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.view.Display
import androidx.core.content.ContextCompat
import com.example.AnyRotateApplication
import com.example.model.RotationMode
import com.example.system.ReversePortraitOverlay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class RotationForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var app: AnyRotateApplication
    private lateinit var overlay: ReversePortraitOverlay
    private lateinit var displayManager: DisplayManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var activationJob: Job? = null
    private var isActivated = false
    private var currentMode: RotationMode = RotationMode.REVERSE_PORTRAIT
    private var lastReattachElapsedMs = 0L

    private val delayedVerifyRunnable = Runnable {
        if (isActivated) {
            verifyAndReattachIfNeeded(allowDriftReattach = true)
        }
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            if (displayId == Display.DEFAULT_DISPLAY && isActivated) {
                verifyAndReattachIfNeeded(allowDriftReattach = true)
            }
        }
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (isActivated && (intent?.action == Intent.ACTION_SCREEN_ON || intent?.action == Intent.ACTION_USER_PRESENT)) {
                verifyAndReattachIfNeeded(allowDriftReattach = true)
                scheduleDelayedVerify(350L)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        app = application as AnyRotateApplication
        overlay = ReversePortraitOverlay(this)
        displayManager = getSystemService(DisplayManager::class.java)
        app.container.notificationHelper.ensureChannels()

        displayManager.registerDisplayListener(displayListener, mainHandler)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep the foreground service and overlay alive (including AnyAuto) after pressing Back or swiping Recents
        if (isActivated) {
            verifyAndReattachIfNeeded(allowDriftReattach = true, forceReattach = true)
            scheduleDelayedVerify(450L)
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DEACTIVATE -> {
                deactivateAndStop(clearPreference = true)
                return START_NOT_STICKY
            }
            ACTION_REPOST_NOTIFICATION -> {
                if (isActivated) {
                    app.container.notificationHelper.updateActiveNotification(currentMode)
                } else {
                    app.container.notificationHelper.cancelActiveNotification()
                    return START_NOT_STICKY
                }
            }
            ACTION_SET_MODE -> {
                val modeName = intent.getStringExtra(EXTRA_ROTATION_MODE)
                val requestedMode = RotationMode.fromStored(modeName)
                activateWithMode(requestedMode)
            }
            ACTION_START -> {
                val modeName = intent.getStringExtra(EXTRA_ROTATION_MODE)
                val requestedMode = if (modeName != null) {
                    RotationMode.fromStored(modeName)
                } else {
                    runBlocking { app.container.preferencesRepository.current().selectedMode }
                }
                activateWithMode(requestedMode)
            }
            null -> {
                val prefs = runBlocking { app.container.preferencesRepository.current() }
                if (prefs.desiredActive) {
                    activateWithMode(prefs.selectedMode)
                } else {
                    deactivateAndStop(clearPreference = false)
                    return START_NOT_STICKY
                }
            }
        }
        return START_STICKY
    }

    private fun activateWithMode(mode: RotationMode) {
        val container = app.container
        val perms = container.permissionManager.snapshot()
        currentMode = mode
        mainHandler.removeCallbacks(delayedVerifyRunnable)

        if (!perms.canEnforceReversePortrait) {
            val missing = perms.missingRequiredLabels.joinToString(", ")
            container.appStateManager.markServiceState(
                running = false,
                desiredActive = false,
                mode = mode,
                overlayAttached = false,
                error = null,
            )
            serviceScope.launch { container.preferencesRepository.setDesiredActive(false) }
            container.notificationHelper.postAlert(
                title = "AnyRotate needs permission",
                message = "Grant $missing to enforce ${mode.displayName}.",
            )
            stopSelfCleanly()
            return
        }

        val notification = container.notificationHelper.buildActiveNotification(mode)
        if (!isActivated) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    startForeground(
                        AnyRotateNotificationHelper.SERVICE_NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                    )
                } else {
                    startForeground(AnyRotateNotificationHelper.SERVICE_NOTIFICATION_ID, notification)
                }
            } catch (t: Throwable) {
                container.appStateManager.markServiceState(
                    running = false,
                    desiredActive = false,
                    mode = mode,
                    overlayAttached = false,
                    error = "Android blocked starting the service: ${t.message ?: t::class.java.simpleName}",
                )
                serviceScope.launch { container.preferencesRepository.setDesiredActive(false) }
                stopSelfCleanly()
                return
            }
        } else {
            container.notificationHelper.updateActiveNotification(mode)
        }

        // Attach/update the overlay synchronously before leaving the app or running async I/O
        val applyResult = overlay.applyMode(mode)
        if (applyResult.isFailure) {
            val err = applyResult.exceptionOrNull()?.message ?: "Could not apply ${mode.displayName}."
            isActivated = false
            container.appStateManager.markServiceState(
                running = false,
                desiredActive = false,
                mode = mode,
                overlayAttached = false,
                error = err,
            )
            serviceScope.launch { container.preferencesRepository.setDesiredActive(false) }
            stopSelfCleanly()
            return
        }

        isActivated = true
        lastReattachElapsedMs = SystemClock.elapsedRealtime()
        container.appStateManager.markServiceState(
            running = true,
            desiredActive = true,
            mode = mode,
            overlayAttached = overlay.isAttached,
        )

        activationJob?.cancel()
        activationJob = serviceScope.launch {
            val prefs = container.preferencesRepository.current()
            if (prefs.savedOriginalRotation == null) {
                val original = container.rotationManager.readCurrentSystemSnapshot()
                if (original != null) {
                    container.preferencesRepository.saveOriginalRotation(original)
                }
            }

            if (!isActive || !isActivated) return@launch

            val written = container.rotationManager.applySystemSettingForMode(mode)
            if (written != null) {
                container.preferencesRepository.saveLastWrittenRotation(written)
            }

            if (!isActive || !isActivated) return@launch

            container.preferencesRepository.setDesiredActive(true)
            container.preferencesRepository.setSelectedMode(mode)
            container.notificationHelper.updateActiveNotification(mode)

            delay(350L)
            if (isActive && isActivated) {
                container.appStateManager.refreshDisplayRotation()
                verifyAndReattachIfNeeded(allowDriftReattach = true)
            }
        }
    }

    private fun scheduleDelayedVerify(delayMs: Long) {
        mainHandler.removeCallbacks(delayedVerifyRunnable)
        mainHandler.postDelayed(delayedVerifyRunnable, delayMs)
    }

    private fun verifyAndReattachIfNeeded(
        allowDriftReattach: Boolean = false,
        forceReattach: Boolean = false,
    ) {
        val container = app.container
        if (!container.permissionManager.hasOverlayPermission()) {
            overlay.detach()
            isActivated = false
            mainHandler.removeCallbacks(delayedVerifyRunnable)
            container.appStateManager.markServiceState(
                running = false,
                desiredActive = false,
                mode = currentMode,
                overlayAttached = false,
                error = "Display over other apps permission was removed.",
            )
            serviceScope.launch {
                restoreOriginalSystemRotation()
                container.preferencesRepository.setDesiredActive(false)
                container.notificationHelper.postAlert(
                    title = "AnyRotate stopped",
                    message = "Display over other apps permission was revoked.",
                )
                stopSelfCleanly()
            }
            return
        }

        val expected = container.rotationManager.expectedSurfaceRotation(currentMode)
        val currentRotation = container.rotationManager.readCurrentDisplayRotation()
        val drifted = expected != null && currentRotation != expected
        val needsAttach = !overlay.isAttached
        val now = SystemClock.elapsedRealtime()
        val cooldownElapsed = (now - lastReattachElapsedMs) >= REATTACH_COOLDOWN_MS

        if (needsAttach || forceReattach || (allowDriftReattach && drifted && cooldownElapsed)) {
            val result = if (needsAttach) {
                overlay.applyMode(currentMode)
            } else {
                overlay.reattach(currentMode)
            }
            if (result.isFailure) {
                isActivated = false
                container.appStateManager.markServiceState(
                    running = false,
                    desiredActive = false,
                    mode = currentMode,
                    overlayAttached = false,
                    error = result.exceptionOrNull()?.message ?: "Overlay detached unexpectedly.",
                )
                stopSelfCleanly()
                return
            }
            lastReattachElapsedMs = now
            // Keep optional system rotation setting aligned when recovering from OEM drift
            val written = container.rotationManager.applySystemSettingForMode(currentMode)
            if (written != null) {
                serviceScope.launch { container.preferencesRepository.saveLastWrittenRotation(written) }
            }
        }
        container.appStateManager.refreshDisplayRotation()
    }

    private fun deactivateAndStop(clearPreference: Boolean) {
        isActivated = false
        mainHandler.removeCallbacks(delayedVerifyRunnable)
        activationJob?.cancel()
        activationJob = null
        overlay.detach()
        // Immediately detach foreground status and remove the ongoing notification
        removeForegroundAndNotification()
        serviceScope.launch {
            restoreOriginalSystemRotation()
            if (clearPreference) {
                app.container.preferencesRepository.setDesiredActive(false)
            }
            app.container.appStateManager.markServiceState(
                running = false,
                desiredActive = false,
                mode = currentMode,
                overlayAttached = false,
            )
            stopSelfCleanly()
        }
    }

    private suspend fun restoreOriginalSystemRotation() {
        val prefsRepo = app.container.preferencesRepository
        val prefs = prefsRepo.current()
        if (prefs.savedOriginalRotation != null || prefs.lastWrittenRotation != null) {
            app.container.rotationManager.restoreSnapshotSafely(
                original = prefs.savedOriginalRotation,
                lastWritten = prefs.lastWrittenRotation,
                forceAutoRotateIfMissing = false,
            )
            prefsRepo.clearRotationSnapshots()
        }
    }

    private fun removeForegroundAndNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        app.container.notificationHelper.cancelActiveNotification()
    }

    private fun stopSelfCleanly() {
        isActivated = false
        mainHandler.removeCallbacks(delayedVerifyRunnable)
        activationJob?.cancel()
        activationJob = null
        overlay.detach()
        removeForegroundAndNotification()
        stopSelf()
    }

    override fun onDestroy() {
        val wasActivated = isActivated
        isActivated = false
        mainHandler.removeCallbacks(delayedVerifyRunnable)
        activationJob?.cancel()
        activationJob = null
        runCatching { displayManager.unregisterDisplayListener(displayListener) }
        runCatching { unregisterReceiver(screenReceiver) }
        overlay.detach()
        app.container.notificationHelper.cancelActiveNotification()
        val prefs = runCatching { runBlocking { app.container.preferencesRepository.current() } }.getOrNull()
        if (wasActivated && prefs?.desiredActive == false) {
            runBlocking { restoreOriginalSystemRotation() }
        }
        app.container.appStateManager.markServiceState(
            running = false,
            desiredActive = prefs?.desiredActive ?: false,
            mode = currentMode,
            overlayAttached = false,
        )
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.service.START"
        const val ACTION_SET_MODE = "com.example.service.SET_MODE"
        const val ACTION_DEACTIVATE = "com.example.service.DEACTIVATE"
        const val ACTION_REPOST_NOTIFICATION = "com.example.service.REPOST_NOTIFICATION"
        const val EXTRA_ROTATION_MODE = "extra_rotation_mode"
        private const val REATTACH_COOLDOWN_MS = 1200L

        fun repostNotificationIfActive(context: Context) {
            val intent = Intent(context, RotationForegroundService::class.java).apply {
                action = ACTION_REPOST_NOTIFICATION
            }
            runCatching { context.startService(intent) }
        }

        fun startService(context: Context, mode: RotationMode? = null): Boolean {
            val intent = Intent(context, RotationForegroundService::class.java).apply {
                action = ACTION_START
                if (mode != null) putExtra(EXTRA_ROTATION_MODE, mode.name)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Throwable) {
                false
            }
        }

        fun setMode(context: Context, mode: RotationMode): Boolean {
            val intent = Intent(context, RotationForegroundService::class.java).apply {
                action = ACTION_SET_MODE
                putExtra(EXTRA_ROTATION_MODE, mode.name)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Throwable) {
                false
            }
        }

        fun stopService(context: Context): Boolean {
            val intent = Intent(context, RotationForegroundService::class.java).apply {
                action = ACTION_DEACTIVATE
            }
            return try {
                context.startService(intent)
                true
            } catch (_: Throwable) {
                context.stopService(Intent(context, RotationForegroundService::class.java))
            }
        }

        fun startReversePortrait(context: Context): Boolean =
            startService(context, RotationMode.REVERSE_PORTRAIT)

        fun stopReversePortrait(context: Context): Boolean = stopService(context)
    }
}
