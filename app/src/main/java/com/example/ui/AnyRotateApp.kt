package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.IntroSplashOverlay
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen

private object Routes {
    const val MAIN = "main"
    const val SETTINGS = "settings"
}

@Composable
fun AnyRotateApp(viewModel: AnyRotateViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var showIntro by rememberSaveable { mutableStateOf(true) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                UiEvent.RequestNotificationPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.openNotificationSettings()
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize(),
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.MAIN,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(Routes.MAIN) {
                    DashboardScreen(
                        state = uiState,
                        onToggleActive = viewModel::onToggleActive,
                        onSelectMode = viewModel::selectMode,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onRequestPermission = viewModel::openPermission,
                        onOpenBattery = viewModel::openBatterySettings,
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = uiState,
                        updateState = updateState,
                        onBack = { navController.popBackStack() },
                        onSetTheme = viewModel::setThemeMode,
                        onToggleStartOnBoot = viewModel::setStartOnBoot,
                        onOpenPermission = viewModel::openPermission,
                        onOpenNotifications = viewModel::openNotificationSettings,
                        onOpenBattery = viewModel::openBatterySettings,
                        onRestoreAutoRotate = viewModel::restoreSystemAutoRotate,
                        onCheckForUpdates = viewModel::checkForUpdates,
                        onDismissUpdateDialog = viewModel::dismissUpdateDialog,
                        onOpenUrl = viewModel::openUrl,
                    )
                }
            }
        }

        if (showIntro) {
            IntroSplashOverlay(
                onFinished = { showIntro = false },
            )
        }
    }
}
