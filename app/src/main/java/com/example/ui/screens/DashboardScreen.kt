package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PermissionId
import com.example.model.RotationMode
import com.example.model.ServiceStatus
import com.example.system.PermissionManager
import com.example.system.RotationManager
import com.example.ui.AnyRotateUiState
import com.example.ui.components.AlignedDivider
import com.example.ui.components.AnyRotateLogo
import com.example.ui.components.IconBadge
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusDot
import com.example.ui.components.StatusRow
import com.example.ui.theme.AnyRotateThemeExtras

private val StopButtonRed = Color(0xFFDC2626)

@Composable
fun DashboardScreen(
    state: AnyRotateUiState,
    onToggleActive: () -> Unit,
    onSelectMode: (RotationMode) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestPermission: (PermissionId) -> Unit,
    onOpenBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val runtime = state.runtime
    val perms = runtime.permissions
    val semantic = AnyRotateThemeExtras.colors

    val isActive = runtime.status == ServiceStatus.ACTIVE
    val selectedMode = if (isActive) runtime.selectedMode else state.preferences.selectedMode

    val statusColor by animateColorAsState(
        targetValue = when (runtime.status) {
            ServiceStatus.ACTIVE -> semantic.activeGreen
            ServiceStatus.NEEDS_PERMISSION -> semantic.warningAmber
            ServiceStatus.ERROR -> semantic.errorRed
            ServiceStatus.INACTIVE -> semantic.inactiveGrey
        },
        animationSpec = tween(220),
        label = "statusColor",
    )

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
            // Balanced Header with Framed Logo Badge & Settings Action
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
            ) {
                AnyRotateLogo(size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Screen orientation controller",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, semantic.divider),
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Status Card (subtle 6% accent sheen when active, generous 20dp padding)
            val cardSurface = MaterialTheme.colorScheme.surface
            val heroBrush = remember(isActive, cardSurface, semantic.activeGreen) {
                if (isActive) {
                    Brush.verticalGradient(
                        colors = listOf(
                            semantic.activeGreen.copy(alpha = 0.08f),
                            cardSurface,
                        ),
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(cardSurface, cardSurface))
                }
            }

            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isActive) semantic.selectedGreenBorder.copy(alpha = 0.30f) else semantic.divider,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .background(heroBrush)
                        .padding(20.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusDot(color = statusColor, size = 8.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = runtime.status.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                            )
                        }
                        if (isActive) {
                            Surface(
                                color = semantic.activeGreen.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, semantic.activeGreen.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = selectedMode.degreeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.activeGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val cardTitle = if (isActive) {
                        selectedMode.displayName
                    } else {
                        "Rotation control stopped"
                    }
                    val cardDescription = when {
                        runtime.status == ServiceStatus.ERROR ->
                            runtime.errorMessage ?: "Could not apply orientation."
                        runtime.status == ServiceStatus.NEEDS_PERMISSION ->
                            "Grant ${perms.missingRequiredLabels.joinToString(" and ")} to begin."
                        isActive && selectedMode == RotationMode.AUTO ->
                            "Full 4-way rotation active across apps."
                        isActive ->
                            "Orientation is locked across supported apps."
                        else ->
                            "Ready: ${selectedMode.displayName}. Tap Activate to start."
                    }

                    AnimatedContent(
                        targetState = cardTitle to cardDescription,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                        },
                        label = "statusCardCopy",
                    ) { (title, desc) ->
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = when (runtime.status) {
                                    ServiceStatus.ERROR -> semantic.errorRed
                                    ServiceStatus.NEEDS_PERMISSION -> semantic.warningAmber
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isActive) {
                        ActiveControlsRow(
                            activeBg = semantic.activeGreenButton,
                            onDeactivate = onToggleActive,
                        )
                    } else {
                        Button(
                            onClick = onToggleActive,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.surfaceElevated,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            border = BorderStroke(1.dp, semantic.divider),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("main_toggle_button"),
                        ) {
                            StatusDot(color = semantic.inactiveGrey, size = 8.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "ACTIVATE",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                        }
                    }
                }
            }

            if (!perms.batteryUnrestricted) {
                Spacer(modifier = Modifier.height(12.dp))
                val isVivo = remember { PermissionManager.isVivoDevice() }
                Surface(
                    color = semantic.warningAmberContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, semantic.warningAmber.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("background_reliability_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        IconBadge(
                            icon = Icons.Outlined.BatteryChargingFull,
                            tint = semantic.warningAmber,
                            backgroundColor = semantic.warningAmber.copy(alpha = 0.16f),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Background reliability",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isVivo) {
                                    "On Vivo, allow Unrestricted battery & enable Autostart so rotation stays locked after pressing Back."
                                } else {
                                    "Allow Unrestricted battery so Android doesn't stop AnyRotate in the background."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onOpenBattery,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.warningAmber,
                                contentColor = if (semantic.warningAmber.luminance() > 0.35f) {
                                    Color(0xFF141005)
                                } else {
                                    Color.White
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("background_allow_button"),
                        ) {
                            Text(
                                text = "Allow",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Orientation Cards with Dedicated Rounded Icon Badges
            SectionLabel("Orientation")

            RotationSelectionGrid(
                selectedMode = selectedMode,
                isServiceActive = isActive,
                onSelectMode = onSelectMode,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Status Card with Razor-Sharp Vertical Text Alignment
            SectionLabel("Status")

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, semantic.divider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    StatusRow(
                        icon = Icons.Outlined.PowerSettingsNew,
                        iconTint = statusColor,
                        title = "Rotation service",
                        value = when (runtime.status) {
                            ServiceStatus.ACTIVE -> "Running"
                            ServiceStatus.INACTIVE -> "Stopped"
                            ServiceStatus.NEEDS_PERMISSION -> "Needs permission"
                            ServiceStatus.ERROR -> "Error"
                        },
                        valueColor = statusColor,
                        valueWeight = FontWeight.SemiBold,
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.ScreenRotation,
                        iconTint = if (isActive && runtime.isDisplayMatchingMode) semantic.activeGreen
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "Current rotation",
                        value = RotationManager.formatDisplayRotation(runtime.displayRotation),
                        valueColor = if (isActive && runtime.isDisplayMatchingMode) {
                            semantic.activeGreen
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Layers,
                        iconTint = if (perms.overlayGranted) semantic.activeGreen else semantic.warningAmber,
                        title = "Display over other apps",
                        value = if (perms.overlayGranted) "Granted" else "Required",
                        valueColor = if (perms.overlayGranted) semantic.activeGreen else semantic.warningAmber,
                        valueWeight = if (perms.overlayGranted) FontWeight.Medium else FontWeight.SemiBold,
                        showChevron = !perms.overlayGranted,
                        onClick = { onRequestPermission(PermissionId.OVERLAY) },
                        modifier = Modifier.testTag("row_overlay_permission"),
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Notifications,
                        iconTint = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                        title = "Notifications",
                        value = if (perms.notificationsGranted) "Granted" else "Permission required",
                        valueColor = if (perms.notificationsGranted) semantic.activeGreen else semantic.warningAmber,
                        valueWeight = if (perms.notificationsGranted) FontWeight.Medium else FontWeight.SemiBold,
                        showChevron = !perms.notificationsGranted,
                        onClick = { onRequestPermission(PermissionId.NOTIFICATIONS) },
                        modifier = Modifier.testTag("row_notifications_permission"),
                    )
                    AlignedDivider()
                    StatusRow(
                        icon = Icons.Outlined.Tune,
                        iconTint = if (perms.writeSettingsGranted) semantic.activeGreen else semantic.inactiveGrey,
                        title = "Modify system settings",
                        value = if (perms.writeSettingsGranted) "Granted" else "Optional",
                        valueColor = if (perms.writeSettingsGranted) semantic.activeGreen else semantic.inactiveGrey,
                        showChevron = !perms.writeSettingsGranted,
                        onClick = { onRequestPermission(PermissionId.WRITE_SETTINGS) },
                        modifier = Modifier.testTag("row_write_settings_permission"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ActiveControlsRow(
    activeBg: Color,
    onDeactivate: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Button(
            onClick = onDeactivate,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeBg,
                contentColor = Color.White,
            ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
            ),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("main_toggle_button"),
        ) {
            StatusDot(color = Color.White, size = 8.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "ACTIVE",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(id = R.drawable.anyrotate_logo_anyauto),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(20.dp),
            )
        }

        // Balanced Red Square Stop / Deactivate Button
        Surface(
            color = StopButtonRed,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .size(width = 58.dp, height = 52.dp)
                .testTag("main_stop_button")
                .clickable(onClick = onDeactivate),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_notif_stop_square),
                    contentDescription = "Deactivate",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun RotationSelectionGrid(
    selectedMode: RotationMode,
    isServiceActive: Boolean,
    onSelectMode: (RotationMode) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val spacing = 8.dp
        val isWide = maxWidth >= 560.dp

        if (isWide) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RotationMode.entries.forEach { mode ->
                    OrientationSelectionCard(
                        mode = mode,
                        selected = selectedMode == mode,
                        isServiceActive = isServiceActive,
                        label = cardPrimaryLabel(mode),
                        subLabel = cardSubLabel(mode),
                        onClick = { onSelectMode(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                OrientationSelectionCard(
                    mode = RotationMode.AUTO,
                    selected = selectedMode == RotationMode.AUTO,
                    isServiceActive = isServiceActive,
                    label = "AnyAuto",
                    subLabel = "4-way sensor overlay",
                    onClick = { onSelectMode(RotationMode.AUTO) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OrientationSelectionCard(
                        mode = RotationMode.PORTRAIT,
                        selected = selectedMode == RotationMode.PORTRAIT,
                        isServiceActive = isServiceActive,
                        label = "Portrait",
                        subLabel = "0°",
                        onClick = { onSelectMode(RotationMode.PORTRAIT) },
                        modifier = Modifier.weight(1f),
                    )
                    OrientationSelectionCard(
                        mode = RotationMode.REVERSE_PORTRAIT,
                        selected = selectedMode == RotationMode.REVERSE_PORTRAIT,
                        isServiceActive = isServiceActive,
                        label = "Reverse Portrait",
                        subLabel = "180°",
                        onClick = { onSelectMode(RotationMode.REVERSE_PORTRAIT) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OrientationSelectionCard(
                        mode = RotationMode.LANDSCAPE,
                        selected = selectedMode == RotationMode.LANDSCAPE,
                        isServiceActive = isServiceActive,
                        label = "Landscape",
                        subLabel = "90°",
                        onClick = { onSelectMode(RotationMode.LANDSCAPE) },
                        modifier = Modifier.weight(1f),
                    )
                    OrientationSelectionCard(
                        mode = RotationMode.REVERSE_LANDSCAPE,
                        selected = selectedMode == RotationMode.REVERSE_LANDSCAPE,
                        isServiceActive = isServiceActive,
                        label = "Reverse Landscape",
                        subLabel = "270°",
                        onClick = { onSelectMode(RotationMode.REVERSE_LANDSCAPE) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OrientationSelectionCard(
    mode: RotationMode,
    selected: Boolean,
    isServiceActive: Boolean,
    label: String,
    subLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = AnyRotateThemeExtras.colors
    val activeSelected = selected && isServiceActive

    val targetBg = when {
        activeSelected -> semantic.selectedGreenBg
        selected -> semantic.surfaceElevated
        else -> MaterialTheme.colorScheme.surface
    }
    val targetBorder = when {
        activeSelected -> semantic.selectedGreenBorder
        selected -> semantic.selectedGreenBorder.copy(alpha = 0.45f)
        else -> semantic.divider
    }
    val targetIconTint = when {
        activeSelected -> semantic.activeGreen
        selected -> semantic.activeGreen.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val targetBadgeBg = when {
        activeSelected -> semantic.activeGreen.copy(alpha = 0.16f)
        selected -> semantic.activeGreen.copy(alpha = 0.10f)
        else -> semantic.surfaceElevated
    }

    val bgColor by animateColorAsState(targetBg, tween(180), label = "cardBg")
    val borderColor by animateColorAsState(targetBorder, tween(180), label = "cardBorder")
    val iconTint by animateColorAsState(targetIconTint, tween(180), label = "cardIcon")
    val badgeBg by animateColorAsState(targetBadgeBg, tween(180), label = "cardBadgeBg")

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (activeSelected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 60.dp)
            .testTag("mode_btn_${mode.name.lowercase()}")
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg),
            ) {
                Icon(
                    painter = painterResource(id = orientationIconFor(mode)),
                    contentDescription = mode.displayName,
                    tint = iconTint,
                    modifier = Modifier.size(if (mode == RotationMode.AUTO) 22.dp else 18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeSelected) semantic.activeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (activeSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                StatusDot(color = semantic.activeGreen, size = 8.dp)
            }
        }
    }
}

private fun cardPrimaryLabel(mode: RotationMode): String = when (mode) {
    RotationMode.AUTO -> "AnyAuto"
    RotationMode.PORTRAIT -> "Portrait"
    RotationMode.REVERSE_PORTRAIT -> "Reverse Portrait"
    RotationMode.LANDSCAPE -> "Landscape"
    RotationMode.REVERSE_LANDSCAPE -> "Reverse Landscape"
}

private fun cardSubLabel(mode: RotationMode): String = when (mode) {
    RotationMode.AUTO -> "4-way"
    RotationMode.PORTRAIT -> "0°"
    RotationMode.REVERSE_PORTRAIT -> "180°"
    RotationMode.LANDSCAPE -> "90°"
    RotationMode.REVERSE_LANDSCAPE -> "270°"
}

private fun orientationIconFor(mode: RotationMode): Int = when (mode) {
    RotationMode.AUTO -> R.drawable.anyrotate_logo_anyauto
    RotationMode.PORTRAIT -> R.drawable.ic_notif_portrait
    RotationMode.REVERSE_PORTRAIT -> R.drawable.ic_notif_rev_portrait
    RotationMode.LANDSCAPE -> R.drawable.ic_notif_landscape
    RotationMode.REVERSE_LANDSCAPE -> R.drawable.ic_notif_rev_landscape
}
