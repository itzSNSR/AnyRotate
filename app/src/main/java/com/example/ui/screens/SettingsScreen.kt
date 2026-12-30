package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.model.PermissionId
import com.example.model.ThemeMode
import com.example.system.UpdateChecker
import com.example.system.UpdateResult
import com.example.ui.AnyRotateUiState
import com.example.ui.components.AlignedDivider
import com.example.ui.components.AnyRotateLogo
import com.example.ui.components.IconBadge
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusRow
import com.example.ui.theme.AnyRotateThemeExtras

@Composable
fun SettingsScreen(
    state: AnyRotateUiState,
    updateState: UpdateResult,
    onBack: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onToggleStartOnBoot: (Boolean) -> Unit,
    onOpenPermission: (PermissionId) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBattery: () -> Unit,
    onRestoreAutoRotate: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onDismissUpdateDialog: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val perms = state.runtime.permissions
    val semantic = AnyRotateThemeExtras.colors
    var showPrivacy by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Crisp Back Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, semantic.divider),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Appearance, startup, permissions & updates",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category 1: APPEARANCE
            SectionLabel("Appearance")
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Outlined.Palette,
                            tint = semantic.activeGreen,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Choose system default, light, or dark appearance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val modes = ThemeMode.entries
                        modes.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.preferences.themeMode == mode,
                                onClick = { onSetTheme(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = semantic.selectedGreenBg,
                                    activeContentColor = semantic.activeGreen,
                                    activeBorderColor = semantic.selectedGreenBorder,
                                    inactiveContainerColor = Color.Transparent,
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    inactiveBorderColor = semantic.divider,
                                ),
                                modifier = Modifier.testTag("theme_${mode.name.lowercase()}"),
                            ) {
                                Text(mode.label)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category 2: STARTUP & ROTATION
            SectionLabel("Startup & Rotation")
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    StatusRow(
                        icon = Icons.Outlined.RestartAlt,
                        iconTint = if (state.preferences.startOnBoot) semantic.activeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Restore after reboot",
                        subtitle = "Re-enable the active orientation after restart",
                        value = "",
                        onClick = { onToggleStartOnBoot(!state.preferences.startOnBoot) },
                        trailing = {
                            Switch(
                                checked = state.preferences.startOnBoot,
                                onCheckedChange = onToggleStartOnBoot,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = semantic.activeGreenButton,
                                    uncheckedThumbColor = semantic.inactiveGrey,
                                    uncheckedTrackColor = semantic.inactiveGreyContainer,
                                    uncheckedBorderColor = semantic.divider,
                                ),
                                modifier = Modifier.testTag("settings_boot_switch"),
                            )
                        },
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Restore,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Restore system auto-rotation",
                        subtitle = "Sets Android rotation back to normal auto-rotate",
                        value = "",
                        showChevron = true,
                        onClick = onRestoreAutoRotate,
                        modifier = Modifier.testTag("settings_restore_auto"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category 3: NOTIFICATIONS
            SectionLabel("Notifications")
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                StatusRow(
                    icon = Icons.Outlined.Notifications,
                    iconTint = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                    title = "Pinned active notification",
                    subtitle = "Fixed until you tap the red Stop button. Gone immediately when deactivated.",
                    value = if (perms.notificationsGranted) "Manage" else "Allow",
                    valueColor = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                    valueWeight = FontWeight.SemiBold,
                    showChevron = true,
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("settings_notifications_row"),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category 4: PERMISSIONS & SYSTEM
            SectionLabel("Permissions & System")
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    StatusRow(
                        icon = Icons.Outlined.Layers,
                        iconTint = if (perms.overlayGranted) semantic.activeGreen else semantic.warningAmber,
                        title = "Display over other apps",
                        value = if (perms.overlayGranted) "Granted" else "Required",
                        valueColor = if (perms.overlayGranted) semantic.activeGreen else semantic.warningAmber,
                        valueWeight = if (perms.overlayGranted) FontWeight.Medium else FontWeight.SemiBold,
                        showChevron = true,
                        onClick = { onOpenPermission(PermissionId.OVERLAY) },
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Notifications,
                        iconTint = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                        title = "Notifications",
                        value = if (perms.notificationsGranted) "Granted" else "Permission required",
                        valueColor = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                        valueWeight = if (perms.notificationsGranted) FontWeight.Medium else FontWeight.SemiBold,
                        showChevron = true,
                        onClick = onOpenNotifications,
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Tune,
                        iconTint = if (perms.writeSettingsGranted) semantic.activeGreen else semantic.inactiveGrey,
                        title = "Modify system settings",
                        value = if (perms.writeSettingsGranted) "Granted" else "Optional",
                        valueColor = if (perms.writeSettingsGranted) semantic.activeGreen else semantic.inactiveGrey,
                        showChevron = true,
                        onClick = { onOpenPermission(PermissionId.WRITE_SETTINGS) },
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.BatteryChargingFull,
                        iconTint = if (perms.batteryUnrestricted) semantic.activeGreen else semantic.warningAmber,
                        title = "Battery optimization",
                        value = if (perms.batteryUnrestricted) "Unrestricted" else "Optimized",
                        valueColor = if (perms.batteryUnrestricted) semantic.activeGreen else semantic.warningAmber,
                        showChevron = true,
                        onClick = onOpenBattery,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Category 5: ABOUT & UPDATES
            SectionLabel("About & Updates")
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    StatusRow(
                        icon = Icons.Outlined.Info,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Version",
                        value = "v${BuildConfig.VERSION_NAME}",
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Code,
                        iconTint = semantic.activeGreen,
                        title = "GitHub repository",
                        subtitle = UpdateChecker.REPO_SLUG,
                        value = "Open",
                        valueColor = semantic.activeGreen,
                        valueWeight = FontWeight.SemiBold,
                        showChevron = true,
                        onClick = { onOpenUrl(UpdateChecker.REPO_URL) },
                        modifier = Modifier.testTag("settings_github_repo_row"),
                    )
                    AlignedDivider()
                    val checking = updateState is UpdateResult.Checking
                    StatusRow(
                        icon = Icons.Outlined.SystemUpdate,
                        iconTint = semantic.activeGreen,
                        title = "Check for update",
                        subtitle = when (updateState) {
                            UpdateResult.Checking -> "Checking ${UpdateChecker.REPO_SLUG}..."
                            is UpdateResult.UpToDate -> "You're on the latest version"
                            is UpdateResult.UpdateAvailable -> "New release ${updateState.latestTag} available"
                            is UpdateResult.NoReleasePublished -> "No releases published yet"
                            is UpdateResult.Error -> "Could not reach GitHub"
                            UpdateResult.Idle -> "Check latest release on GitHub"
                        },
                        value = "",
                        showChevron = !checking,
                        onClick = if (!checking) onCheckForUpdates else null,
                        trailing = if (checking) {
                            {
                                CircularProgressIndicator(
                                    color = semantic.activeGreen,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("settings_check_update_row"),
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.HelpOutline,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "How it works",
                        subtitle = "Uses a transparent 1×1 WindowManager overlay for AnyAuto 4-way and locked orientations across supported apps. No Accessibility Service, no Usage Access, and no root.",
                        value = "",
                        allowMultiLineSubtitle = true,
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.PrivacyTip,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Privacy",
                        subtitle = "All preferences stay on your device. No tracking or ads.",
                        value = "",
                        showChevron = true,
                        onClick = { showPrivacy = true },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("settings_privacy_row"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Branded Settings Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                AnyRotateLogo(size = 24.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AnyRotate v${BuildConfig.VERSION_NAME}  ·  ${UpdateChecker.REPO_SLUG}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Privacy") },
            text = {
                Text(
                    "AnyRotate stores your theme, boot preference, and selected orientation locally on your device using Android DataStore. It does not collect personal data, track foreground apps, or display ads. Network access is only used when you tap Check for update to query GitHub releases.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) { Text("Close") }
            },
        )
    }

    when (updateState) {
        is UpdateResult.UpdateAvailable -> {
            AlertDialog(
                onDismissRequest = onDismissUpdateDialog,
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Update available (${updateState.latestTag})") },
                text = {
                    Text(
                        buildString {
                            append("Installed: v${updateState.currentVersion}\nLatest: ${updateState.latestTag}")
                            if (updateState.releaseNotes.isNotBlank()) {
                                append("\n\n")
                                append(updateState.releaseNotes.take(400))
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onOpenUrl(updateState.releaseUrl)
                            onDismissUpdateDialog()
                        },
                    ) { Text("Open release") }
                },
                dismissButton = {
                    TextButton(onClick = onDismissUpdateDialog) { Text("Later") }
                },
            )
        }
        is UpdateResult.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismissUpdateDialog,
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Up to date") },
                text = {
                    Text(
                        "You're running the latest version (v${updateState.currentVersion}).",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(onClick = onDismissUpdateDialog) { Text("OK") }
                },
            )
        }
        is UpdateResult.NoReleasePublished -> {
            AlertDialog(
                onDismissRequest = onDismissUpdateDialog,
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("No releases yet") },
                text = {
                    Text(
                        "No GitHub release was found for ${UpdateChecker.REPO_SLUG} yet.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onOpenUrl(updateState.repoUrl)
                            onDismissUpdateDialog()
                        },
                    ) { Text("Open GitHub") }
                },
                dismissButton = {
                    TextButton(onClick = onDismissUpdateDialog) { Text("Close") }
                },
            )
        }
        is UpdateResult.Error -> {
            AlertDialog(
                onDismissRequest = onDismissUpdateDialog,
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Update check failed") },
                text = { Text(updateState.message, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = {
                    TextButton(onClick = onDismissUpdateDialog) { Text("Close") }
                },
            )
        }
        UpdateResult.Idle, UpdateResult.Checking -> Unit
    }
}
