package com.example.service

import com.example.model.RotationMode
import com.example.model.RuntimeState
import com.example.model.ServiceStatus
import com.example.system.PermissionManager
import com.example.system.RotationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

class AppStateManager(
    private val permissionManager: PermissionManager,
    private val rotationManager: RotationManager,
) {
    private val serviceRunningFlag = AtomicBoolean(false)
    private val _state = MutableStateFlow(RuntimeState())
    val state: StateFlow<RuntimeState> = _state.asStateFlow()

    fun isServiceActive(): Boolean = serviceRunningFlag.get()

    fun markServiceState(
        running: Boolean,
        desiredActive: Boolean,
        mode: RotationMode,
        overlayAttached: Boolean,
        error: String? = null,
    ) {
        serviceRunningFlag.set(running)
        reconcileInternal(
            desiredActiveOverride = desiredActive,
            modeOverride = mode,
            overlayAttachedOverride = overlayAttached,
            errorOverride = error,
        )
    }

    fun reconcile(desiredActive: Boolean, mode: RotationMode) {
        reconcileInternal(
            desiredActiveOverride = desiredActive,
            modeOverride = mode,
            overlayAttachedOverride = null,
            errorOverride = null,
        )
    }

    fun refreshDisplayRotation() {
        val currentRotation = rotationManager.readCurrentDisplayRotation()
        val systemSnap = rotationManager.readCurrentSystemSnapshot()
        _state.update { current ->
            val expected = rotationManager.expectedSurfaceRotation(current.selectedMode)
            val matches = expected == null || currentRotation == expected
            val msg = if (current.status == ServiceStatus.ACTIVE) {
                buildActiveMessage(current.selectedMode, currentRotation, matches)
            } else {
                current.statusMessage
            }
            current.copy(
                displayRotation = currentRotation,
                expectedSurfaceRotation = expected,
                isDisplayMatchingMode = matches,
                systemRotationSnapshot = systemSnap,
                statusMessage = msg,
            )
        }
    }

    private fun reconcileInternal(
        desiredActiveOverride: Boolean,
        modeOverride: RotationMode,
        overlayAttachedOverride: Boolean?,
        errorOverride: String?,
    ) {
        val perms = permissionManager.snapshot()
        val running = serviceRunningFlag.get() && perms.overlayGranted
        if (!perms.overlayGranted) {
            serviceRunningFlag.set(false)
        }
        val overlayAttached = overlayAttachedOverride ?: running
        val currentRotation = rotationManager.readCurrentDisplayRotation()
        val expected = rotationManager.expectedSurfaceRotation(modeOverride)
        val matches = expected == null || currentRotation == expected
        val systemSnap = rotationManager.readCurrentSystemSnapshot()

        _state.update { current ->
            val err = errorOverride ?: if (running || !desiredActiveOverride) null else current.errorMessage
            val resolvedStatus = when {
                running -> ServiceStatus.ACTIVE
                err != null -> ServiceStatus.ERROR
                !perms.canEnforceReversePortrait -> ServiceStatus.NEEDS_PERMISSION
                else -> ServiceStatus.INACTIVE
            }
            val message = when (resolvedStatus) {
                ServiceStatus.ACTIVE -> buildActiveMessage(modeOverride, currentRotation, matches)
                ServiceStatus.NEEDS_PERMISSION ->
                    "Required: ${perms.missingRequiredLabels.joinToString(", ")}"
                ServiceStatus.ERROR -> err ?: "Could not start rotation control."
                ServiceStatus.INACTIVE -> "Normal Android rotation is restored."
            }
            current.copy(
                status = resolvedStatus,
                desiredActive = desiredActiveOverride,
                selectedMode = modeOverride,
                overlayAttached = overlayAttached,
                permissions = perms,
                displayRotation = currentRotation,
                expectedSurfaceRotation = expected,
                isDisplayMatchingMode = matches,
                systemRotationSnapshot = systemSnap,
                statusMessage = message,
                errorMessage = err,
            )
        }
    }

    private fun buildActiveMessage(
        mode: RotationMode,
        currentRotation: Int,
        matches: Boolean,
    ): String = when {
        mode == RotationMode.AUTO -> "AnyAuto 4-way overlay active (0°/90°/180°/270°)."
        matches -> "Display is locked in ${mode.displayName}."
        else -> "Enforcing ${mode.displayName}. Current display: ${RotationManager.formatDisplayRotation(currentRotation)}."
    }
}
