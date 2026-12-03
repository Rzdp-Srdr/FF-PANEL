package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.data.PanelSettingsState
import com.example.shizuku.ShizukuStatus
import com.example.ui.MainViewModel
import com.example.ui.components.PanelSettingSwitchRow
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.components.ShizukuStatusIndicator
import com.example.ui.components.TacticalGridBackdrop
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppLauncherHelper
import kotlinx.coroutines.launch

@Composable
fun Screen4Settings(
    viewModel: MainViewModel,
    settingsState: PanelSettingsState,
    shizukuStatus: ShizukuStatus,
    onNavigateBack: () -> Unit,
    onNavigateToShizuku: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val panelColors = LocalPanelColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showResetDialog by remember { mutableStateOf(false) }
    var showChangePasscodeDialog by remember { mutableStateOf(false) }
    var overlayGranted by remember { mutableStateOf(AppLauncherHelper.hasOverlayPermission(context)) }
    var notificationsGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayGranted = AppLauncherHelper.hasOverlayPermission(context)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationsGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                }
                viewModel.refreshPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = panelColors.voidBackground,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TacticalGridBackdrop()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "SETTINGS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Password, overlay tuning, power & permissions",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Top Section: Change / Reset Password
                    PanelSurfaceCard(accentBorder = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CHANGE / RESET PASSWORD", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (settingsState.customPasscodeHash != null) {
                                "Custom 4-digit passcode is active."
                            } else {
                                "Default password (0608) is active."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showChangePasscodeDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("settings_change_passcode_btn"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = panelColors.primaryAccent,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "CHANGE PASSWORD",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.resetPasscodeToDefault()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Password reset to default (0608).")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("settings_reset_passcode_btn"),
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, panelColors.borderSubtle)
                            ) {
                                Text(
                                    text = "RESET TO 0608",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Overlay Transparency & Size
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Layers, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("OVERLAY APPEARANCE", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Overlay Transparency: ${(settingsState.overlayAppearance.alpha * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Slider(
                            value = settingsState.overlayAppearance.alpha,
                            onValueChange = { viewModel.updateOverlayAppearance(alpha = it) },
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = panelColors.primaryAccent,
                                activeTrackColor = panelColors.primaryAccent
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Overlay Size Scale: ${String.format("%.2fx", settingsState.overlayAppearance.scale)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Slider(
                            value = settingsState.overlayAppearance.scale,
                            onValueChange = { viewModel.updateOverlayAppearance(scale = it) },
                            valueRange = 0.80f..1.25f,
                            colors = SliderDefaults.colors(
                                thumbColor = panelColors.primaryAccent,
                                activeTrackColor = panelColors.primaryAccent
                            )
                        )
                    }

                    // Animation & Battery-Friendly Operation
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Animation, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PERFORMANCE & MOTION", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        PanelSettingSwitchRow(
                            title = "Smooth UI Animations",
                            subtitle = "Enable spring transitions and neon pulse indicators",
                            checked = settingsState.animationsEnabled,
                            onCheckedChange = viewModel::setAnimationsEnabled
                        )

                        PanelSettingSwitchRow(
                            title = "Battery-Friendly Operation",
                            subtitle = "Slows background Shizuku polling and pauses ambient animations",
                            checked = settingsState.batteryFriendlyMode,
                            onCheckedChange = viewModel::setBatteryFriendlyMode
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { AppLauncherHelper.openBatteryOptimizationSettings(context) },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, panelColors.borderSubtle)
                        ) {
                            Icon(Icons.Outlined.BatterySaver, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SYSTEM BATTERY SETTINGS", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }

                    // Shizuku Connection Info
                    PanelSurfaceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Terminal, contentDescription = null, tint = panelColors.primaryAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SHIZUKU CONNECTION", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            ShizukuStatusIndicator(
                                isOnline = shizukuStatus.isServiceOnline,
                                animationsEnabled = settingsState.animationsEnabled,
                                batteryFriendly = settingsState.batteryFriendlyMode,
                                large = false
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${shizukuStatus.statusMessage} (${shizukuStatus.authorizationLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onNavigateToShizuku,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("settings_open_shizuku_btn"),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.6f))
                        ) {
                            Text("OPEN SHIZUKU INFORMATION", style = MaterialTheme.typography.labelLarge, color = panelColors.primaryAccent)
                        }
                    }

                    // Permission Management
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Security, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PERMISSION MANAGEMENT", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        PermissionStatusRow(
                            name = "Display Over Other Apps",
                            granted = overlayGranted,
                            actionLabel = if (overlayGranted) "MANAGE" else "GRANT",
                            onClick = { AppLauncherHelper.openOverlayPermissionSettings(context) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PermissionStatusRow(
                            name = "Foreground Notifications",
                            granted = notificationsGranted,
                            actionLabel = if (notificationsGranted) "MANAGE" else "ALLOW",
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsGranted) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    AppLauncherHelper.openAppNotificationSettings(context)
                                }
                            }
                        )
                    }

                    // Application Information
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("APPLICATION INFORMATION", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        InfoKeyValueRow("Application", "FF Panel")
                        InfoKeyValueRow("Version", BuildConfig.VERSION_NAME)
                        InfoKeyValueRow("Package ID", BuildConfig.APPLICATION_ID)
                        InfoKeyValueRow("Developer", "RX Hackers")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    AppLauncherHelper.openUrl(context, AppLauncherHelper.INSTAGRAM_URL)
                                }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Instagram", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("@onlybout.raj", style = MaterialTheme.typography.labelMedium, color = panelColors.primaryAccent)
                        }
                    }

                    // Reset Settings
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("settings_reset_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = panelColors.statusOffline.copy(alpha = 0.16f),
                            contentColor = panelColors.statusOffline
                        ),
                        border = BorderStroke(1.dp, panelColors.statusOffline.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RESET ALL SETTINGS", style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = panelColors.cardBackground,
            title = { Text("Reset All Settings?", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
            text = {
                Text(
                    "This restores overlay size/opacity, Streamer Mode, default password (0608), and saved session preferences to factory defaults.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllSettings()
                        showResetDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("All settings reset to defaults.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = panelColors.primaryAccent)
                ) {
                    Text("RESET")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }

    if (showChangePasscodeDialog) {
        ChangePasscodeDialog(
            onDismiss = { showChangePasscodeDialog = false },
            onSavePasscode = { newCode, confirmCode ->
                val error = viewModel.updatePasscode(newCode, confirmCode)
                if (error == null) {
                    showChangePasscodeDialog = false
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("4-digit passcode updated.")
                    }
                }
                error
            }
        )
    }
}

@Composable
private fun ChangePasscodeDialog(
    onDismiss: () -> Unit,
    onSavePasscode: (String, String) -> String?
) {
    val panelColors = LocalPanelColors.current
    var newCode by remember { mutableStateOf("") }
    var confirmCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = panelColors.cardBackground,
        title = {
            Text(
                text = "Set 4-Digit Passcode",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter and confirm a new 4-digit numeric passcode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = newCode,
                    onValueChange = { input ->
                        newCode = input.filter { it.isDigit() }.take(4)
                        errorMsg = null
                    },
                    singleLine = true,
                    label = { Text("New 4-Digit Passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorMsg != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = panelColors.primaryAccent,
                        unfocusedBorderColor = panelColors.borderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_new_passcode_input")
                )
                OutlinedTextField(
                    value = confirmCode,
                    onValueChange = { input ->
                        confirmCode = input.filter { it.isDigit() }.take(4)
                        errorMsg = null
                    },
                    singleLine = true,
                    label = { Text("Confirm 4-Digit Passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorMsg != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = panelColors.primaryAccent,
                        unfocusedBorderColor = panelColors.borderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_confirm_passcode_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = panelColors.statusOffline,
                        modifier = Modifier.testTag("settings_passcode_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { errorMsg = onSavePasscode(newCode, confirmCode) },
                colors = ButtonDefaults.buttonColors(containerColor = panelColors.primaryAccent),
                modifier = Modifier.testTag("settings_save_passcode_btn")
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun PermissionStatusRow(
    name: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(panelColors.cardElevated.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(
                text = if (granted) "Granted" else "Not Granted",
                style = MaterialTheme.typography.labelSmall,
                color = if (granted) panelColors.statusOnline else panelColors.warning
            )
        }
        OutlinedButton(
            onClick = onClick,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, panelColors.borderSubtle)
        ) {
            Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
private fun InfoKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}
