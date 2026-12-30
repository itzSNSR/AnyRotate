package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AnyRotateApplication
import com.example.BuildConfig
import com.example.data.AppPreferences
import com.example.model.PermissionId
import com.example.model.RotationMode
import com.example.model.RuntimeState
import com.example.model.ServiceStatus
import com.example.model.ThemeMode
import com.example.service.RotationForegroundService
import com.example.system.UpdateChecker
import com.example.system.UpdateResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnyRotateUiState(
    val runtime: RuntimeState = RuntimeState(),
    val preferences: AppPreferences = AppPreferences(),
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data object RequestNotificationPermission : UiEvent
}

class AnyRotateViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AnyRotateApplication
    private val container = app.container

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _updateState = MutableStateFlow<UpdateResult>(UpdateResult.Idle)
    val updateState: StateFlow<UpdateResult> = _updateState.asStateFlow()

    val uiState: StateFlow<AnyRotateUiState> = combine(
        container.appStateManager.state,
        container.preferencesRepository.preferences,
    ) { runtime, prefs ->
        AnyRotateUiState(runtime = runtime, preferences = prefs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnyRotateUiState(runtime = container.appStateManager.state.value),
    )

    init {
        reconcileOnResume(attemptRecovery = true)
    }

    fun reconcileOnResume(attemptRecovery: Boolean = false) {
        viewModelScope.launch {
            val prefs = container.preferencesRepository.preferences.first()
            container.appStateManager.reconcile(
                desiredActive = prefs.desiredActive,
                mode = prefs.selectedMode,
            )

            if (attemptRecovery &&
                prefs.desiredActive &&
                !container.appStateManager.isServiceActive() &&
                container.permissionManager.snapshot().canEnforceReversePortrait
            ) {
                RotationForegroundService.startService(app, prefs.selectedMode)
            } else if (!container.appStateManager.isServiceActive()) {
                // Guarantee no lingering active notification exists while service is stopped
                container.notificationHelper.cancelActiveNotification()
            }
        }
    }

    fun onToggleActive() {
        val current = uiState.value.runtime
        if (current.status == ServiceStatus.ACTIVE) {
            deactivate()
        } else {
            activate(uiState.value.preferences.selectedMode)
        }
    }

    fun selectMode(mode: RotationMode) {
        viewModelScope.launch {
            container.preferencesRepository.setSelectedMode(mode)
            val perms = container.permissionManager.snapshot()
            if (!perms.overlayGranted) {
                container.appStateManager.reconcile(desiredActive = false, mode = mode)
                _events.tryEmit(UiEvent.ShowMessage("Allow Display over other apps to run ${mode.displayName}."))
                container.permissionManager.openOverlaySettings()
                return@launch
            }
            if (!perms.notificationsGranted) {
                _events.tryEmit(UiEvent.RequestNotificationPermission)
                return@launch
            }
            container.preferencesRepository.setDesiredActive(true)
            val started = RotationForegroundService.setMode(app, mode)
            if (!started) {
                container.preferencesRepository.setDesiredActive(false)
                container.appStateManager.markServiceState(
                    running = false,
                    desiredActive = false,
                    mode = mode,
                    overlayAttached = false,
                    error = "Android prevented starting the rotation service.",
                )
            }
        }
    }

    fun activate(mode: RotationMode = uiState.value.preferences.selectedMode) {
        val perms = container.permissionManager.snapshot()
        if (!perms.overlayGranted) {
            viewModelScope.launch {
                container.appStateManager.reconcile(desiredActive = false, mode = mode)
            }
            _events.tryEmit(UiEvent.ShowMessage("Allow Display over other apps to enforce rotation."))
            container.permissionManager.openOverlaySettings()
            return
        }

        if (!perms.notificationsGranted) {
            _events.tryEmit(UiEvent.RequestNotificationPermission)
            return
        }

        viewModelScope.launch {
            container.preferencesRepository.setDesiredActive(true)
            container.preferencesRepository.setSelectedMode(mode)
            val started = RotationForegroundService.startService(app, mode)
            if (!started) {
                container.preferencesRepository.setDesiredActive(false)
                container.appStateManager.markServiceState(
                    running = false,
                    desiredActive = false,
                    mode = mode,
                    overlayAttached = false,
                    error = "Android prevented starting the rotation service.",
                )
                _events.tryEmit(UiEvent.ShowMessage("Could not start rotation service."))
            }
        }
    }

    fun deactivate() {
        viewModelScope.launch {
            container.preferencesRepository.setDesiredActive(false)
            val wasRunning = container.appStateManager.isServiceActive()
            RotationForegroundService.stopService(app)
            if (!wasRunning) {
                container.notificationHelper.cancelActiveNotification()
                container.appStateManager.markServiceState(
                    running = false,
                    desiredActive = false,
                    mode = uiState.value.preferences.selectedMode,
                    overlayAttached = false,
                )
            }
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        reconcileOnResume(attemptRecovery = false)
        if (granted) {
            if (container.permissionManager.hasOverlayPermission()) {
                activate(uiState.value.preferences.selectedMode)
            }
        } else {
            _events.tryEmit(UiEvent.ShowMessage("Notification permission is needed for the rotation control bar."))
        }
    }

    fun openPermission(permissionId: PermissionId) {
        if (permissionId == PermissionId.NOTIFICATIONS) {
            _events.tryEmit(UiEvent.RequestNotificationPermission)
        } else {
            container.permissionManager.openSettingsFor(permissionId)
        }
    }

    fun openNotificationSettings() {
        container.permissionManager.openNotificationSettings()
    }

    fun openBatterySettings() {
        container.permissionManager.openBatteryOptimizationSettings()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            container.preferencesRepository.setThemeMode(mode)
        }
    }

    fun setStartOnBoot(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setStartOnBoot(enabled)
        }
    }

    fun restoreSystemAutoRotate() {
        if (!container.permissionManager.hasWriteSettings()) {
            _events.tryEmit(UiEvent.ShowMessage("Allow Modify system settings to restore system auto-rotation."))
            container.permissionManager.openWriteSettings()
            return
        }
        viewModelScope.launch {
            val ok = container.rotationManager.enableSystemAutoRotate()
            if (ok) {
                container.preferencesRepository.clearRotationSnapshots()
                container.appStateManager.refreshDisplayRotation()
                _events.tryEmit(UiEvent.ShowMessage("System auto-rotation restored."))
            } else {
                _events.tryEmit(UiEvent.ShowMessage("Could not update system rotation setting."))
            }
        }
    }

    fun checkForUpdates() {
        if (_updateState.value is UpdateResult.Checking) return
        _updateState.value = UpdateResult.Checking
        viewModelScope.launch {
            _updateState.value = UpdateChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
        }
    }

    fun dismissUpdateDialog() {
        if (_updateState.value !is UpdateResult.Checking) {
            _updateState.value = UpdateResult.Idle
        }
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(intent)
        } catch (_: Throwable) {
            _events.tryEmit(UiEvent.ShowMessage("No browser app found to open link."))
        }
    }
}
