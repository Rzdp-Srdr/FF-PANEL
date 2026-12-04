package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PanelSettingsState
import com.example.shizuku.ShizukuStatus
import com.example.ui.MainViewModel
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.components.ShizukuStatusIndicator
import com.example.ui.components.TacticalGridBackdrop
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppLauncherHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Screen5Shizuku(
    viewModel: MainViewModel,
    settingsState: PanelSettingsState,
    shizukuStatus: ShizukuStatus,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val panelColors = LocalPanelColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val formattedTime = remember(shizukuStatus.lastCheckedMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(shizukuStatus.lastCheckedMillis))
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
                                .testTag("shizuku_back_button")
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
                                text = "SHIZUKU INFORMATION",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Official Shizuku API binder & authorization diagnostics",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Service Status Hero Card
                    PanelSurfaceCard(accentBorder = shizukuStatus.isServiceOnline) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ShizukuStatusIndicator(
                                isOnline = shizukuStatus.isServiceOnline,
                                animationsEnabled = settingsState.animationsEnabled,
                                batteryFriendly = settingsState.batteryFriendlyMode,
                                large = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = shizukuStatus.statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    // Authorization Status Card
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AUTHORIZATION STATUS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        DiagnosticRow("Permission State", shizukuStatus.authorizationLabel)
                        DiagnosticRow(
                            "Shizuku Manager App",
                            if (shizukuStatus.isShizukuAppInstalled) "Installed" else "Not Installed"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (shizukuStatus.isBinderConnected && !shizukuStatus.isPermissionGranted) {
                            NeonPrimaryButton(
                                text = "REQUEST SHIZUKU PERMISSION",
                                onClick = {
                                    val launched = viewModel.requestShizukuPermission()
                                    if (!launched) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Shizuku service is not reachable.")
                                        }
                                    }
                                },
                                testTag = "shizuku_request_permission_btn"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.refreshShizuku()
                                    val updated = viewModel.shizukuStatus.value
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            when {
                                                updated.isServiceOnline -> "Shizuku online & authorized."
                                                updated.isBinderConnected -> "Binder connected. Tap Request Shizuku Permission."
                                                else -> "Shizuku service offline. Checked at $formattedTime."
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("shizuku_reconnect_btn"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = panelColors.primaryAccent,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RECONNECT", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = { AppLauncherHelper.openShizukuAppOrPlayStore(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, panelColors.borderSubtle)
                            ) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SHIZUKU APP", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }

                    // Connection Information
                    PanelSurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Terminal, contentDescription = null, tint = panelColors.primaryAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CONNECTION INFORMATION", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        DiagnosticRow(
                            "Binder Status",
                            if (shizukuStatus.isBinderConnected) "Connected (Ping OK)" else "Disconnected"
                        )
                        DiagnosticRow(
                            "Shizuku API Version",
                            shizukuStatus.apiVersion?.toString() ?: "N/A"
                        )
                        DiagnosticRow("Privilege Mode", shizukuStatus.privilegeMode)
                        DiagnosticRow("Last Refreshed", formattedTime)
                    }

                    // Permission Instructions
                    PanelSurfaceCard {
                        Text("PERMISSION INSTRUCTIONS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))

                        val steps = listOf(
                            "1. Install the official Shizuku Manager app (moe.shizuku.privileged.api) on your Android device.",
                            "2. Open Shizuku and start the service via Wireless Debugging (Android 11+) or USB ADB command.",
                            "3. Return to FF Panel and tap RECONNECT above to detect the active Shizuku binder.",
                            "4. Tap REQUEST SHIZUKU PERMISSION and choose 'Allow all the time' in the Shizuku prompt.",
                            "5. Note: Shizuku is optional. Floating overlay, Streamer Mode, and Free Fire launch work even when Shizuku is offline."
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(panelColors.cardElevated.copy(alpha = 0.65f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            steps.forEach { step ->
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}
