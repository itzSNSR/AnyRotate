package com.example.model

import android.content.pm.ActivityInfo
import android.view.Surface

enum class RotationMode(
    val displayName: String,
    val shortLabel: String,
    val degreeLabel: String,
    val screenOrientation: Int,
) {
    AUTO(
        displayName = "AnyAuto",
        shortLabel = "AnyAuto",
        degreeLabel = "4-WAY",
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR,
    ),
    PORTRAIT(
        displayName = "Portrait (0°)",
        shortLabel = "Port",
        degreeLabel = "0°",
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
    ),
    REVERSE_PORTRAIT(
        displayName = "Reverse Portrait (180°)",
        shortLabel = "180°",
        degreeLabel = "180°",
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
    ),
    LANDSCAPE(
        displayName = "Landscape (90°)",
        shortLabel = "Land",
        degreeLabel = "90°",
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
    ),
    REVERSE_LANDSCAPE(
        displayName = "Reverse Landscape (270°)",
        shortLabel = "270°",
        degreeLabel = "270°",
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
    );

    companion object {
        fun fromStored(value: String?): RotationMode =
            entries.firstOrNull { it.name == value } ?: REVERSE_PORTRAIT
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class ServiceStatus(val label: String) {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    NEEDS_PERMISSION("Permission needed"),
    ERROR("Error"),
}

data class SystemRotationSnapshot(
    val accelerometerRotation: Int,
    val userRotation: Int,
) {
    fun summary(): String = if (accelerometerRotation == 1) {
        "Auto-rotate"
    } else {
        when (userRotation) {
            Surface.ROTATION_0 -> "Portrait (0°)"
            Surface.ROTATION_90 -> "Landscape (90°)"
            Surface.ROTATION_180 -> "Reverse Portrait (180°)"
            Surface.ROTATION_270 -> "Reverse Landscape (270°)"
            else -> "Locked"
        }
    }
}

enum class PermissionId {
    OVERLAY,
    NOTIFICATIONS,
    WRITE_SETTINGS,
    BATTERY_OPTIMIZATION,
}

data class PermissionSnapshot(
    val overlayGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val writeSettingsGranted: Boolean = false,
    val batteryUnrestricted: Boolean = false,
) {
    val canEnforceReversePortrait: Boolean
        get() = overlayGranted && notificationsGranted

    val missingRequiredLabels: List<String>
        get() = buildList {
            if (!overlayGranted) add("Display over other apps")
            if (!notificationsGranted) add("Notifications")
        }
}

data class RuntimeState(
    val status: ServiceStatus = ServiceStatus.INACTIVE,
    val desiredActive: Boolean = false,
    val selectedMode: RotationMode = RotationMode.REVERSE_PORTRAIT,
    val overlayAttached: Boolean = false,
    val permissions: PermissionSnapshot = PermissionSnapshot(),
    val displayRotation: Int = Surface.ROTATION_0,
    val expectedSurfaceRotation: Int? = Surface.ROTATION_180,
    val isDisplayMatchingMode: Boolean = false,
    val systemRotationSnapshot: SystemRotationSnapshot? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
)
