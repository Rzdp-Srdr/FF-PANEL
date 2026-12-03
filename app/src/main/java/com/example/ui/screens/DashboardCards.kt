package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PanelSettingsState
import com.example.data.UserSessionState
import com.example.ui.components.FFPanelLogoBadge
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun UserProfileDashboardCard(
    userSession: UserSessionState,
    onUpdateDisplayName: (String) -> String?,
    onSignOut: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    var showEditNameDialog by remember { mutableStateOf(false) }

    PanelSurfaceCard(accentBorder = userSession.hasDisplayName) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = panelColors.primaryAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "USER PROFILE",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (userSession.rememberMeUnlocked) {
                    panelColors.statusOnline.copy(alpha = 0.14f)
                } else {
                    panelColors.cardElevated
                },
                border = BorderStroke(
                    1.dp,
                    if (userSession.rememberMeUnlocked) panelColors.statusOnline else panelColors.borderSubtle
                )
            ) {
                Text(
                    text = if (userSession.rememberMeUnlocked) "REMEMBERED" else "ACTIVE SESSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (userSession.rememberMeUnlocked) panelColors.statusOnline else TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(panelColors.cardElevated.copy(alpha = 0.7f))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FFPanelLogoBadge(size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (userSession.hasDisplayName) {
                        "Saved as ${userSession.displayName}"
                    } else {
                        "Guest Mode"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (userSession.hasDisplayName) {
                        "Active player name"
                    } else {
                        "Tap Edit Name to set what we should call you"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (userSession.hasDisplayName) panelColors.statusOnline else TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { showEditNameDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("profile_edit_name_button"),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = panelColors.primaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "EDIT NAME",
                    style = MaterialTheme.typography.labelMedium,
                    color = panelColors.primaryAccent
                )
            }

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("profile_sign_out_button"),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, panelColors.statusOffline.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = panelColors.statusOffline,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SIGN OUT",
                    style = MaterialTheme.typography.labelMedium,
                    color = panelColors.statusOffline
                )
            }
        }
    }

    if (showEditNameDialog) {
        EditNameDialog(
            initialName = userSession.displayName.orEmpty(),
            onDismiss = { showEditNameDialog = false },
            onSave = { name ->
                val error = onUpdateDisplayName(name)
                if (error == null) {
                    showEditNameDialog = false
                }
                error
            }
        )
    }
}

@Composable
private fun EditNameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> String?
) {
    val panelColors = LocalPanelColors.current
    var text by remember(initialName) { mutableStateOf(initialName) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = panelColors.cardBackground,
        title = {
            Text(text = "What should we call you?", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { input ->
                        text = input.take(24)
                        errorMsg = null
                    },
                    singleLine = true,
                    label = { Text("Display Name") },
                    placeholder = { Text("Enter your name") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    isError = errorMsg != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = panelColors.primaryAccent,
                        unfocusedBorderColor = panelColors.borderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = panelColors.statusOffline
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { errorMsg = onSave(text) },
                colors = ButtonDefaults.buttonColors(containerColor = panelColors.primaryAccent)
            ) {
                Text("SAVE NAME")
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
fun FloatingPanelDashboardCard(
    settingsState: PanelSettingsState,
    hasOverlayPermission: Boolean,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onOpenOverlayExpanded: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    val panelColors = LocalPanelColors.current

    PanelSurfaceCard(accentBorder = settingsState.overlayRunning) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Layers,
                    contentDescription = null,
                    tint = panelColors.primaryAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FLOATING OVERLAY",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (settingsState.overlayRunning) {
                    panelColors.statusOnline.copy(alpha = 0.14f)
                } else {
                    panelColors.cardElevated
                },
                border = BorderStroke(
                    1.dp,
                    if (settingsState.overlayRunning) panelColors.statusOnline else panelColors.borderSubtle
                )
            ) {
                Text(
                    text = if (settingsState.overlayRunning) "ACTIVE" else "STANDBY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (settingsState.overlayRunning) panelColors.statusOnline else TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Launch the standalone draggable Floating Overlay. Visual settings and Aim Control live inside the overlay.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (!hasOverlayPermission) {
            OutlinedButton(
                onClick = onRequestOverlayPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("grant_overlay_btn"),
                border = BorderStroke(1.dp, panelColors.warning)
            ) {
                Text(
                    text = "ENABLE OVERLAY PERMISSION",
                    color = panelColors.warning,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = if (settingsState.overlayRunning) onStopOverlay else onStartOverlay,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("toggle_overlay_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settingsState.overlayRunning) {
                            panelColors.cardElevated
                        } else {
                            panelColors.primaryAccent
                        },
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = if (settingsState.overlayRunning) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (settingsState.overlayRunning) "STOP OVERLAY" else "LAUNCH OVERLAY",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenOverlayExpanded,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_overlay_button"),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "OPEN",
                        color = panelColors.primaryAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun StreamerModeDashboardCard(
    streamerMode: Boolean,
    onToggleStreamerMode: (Boolean) -> Unit
) {
    val panelColors = LocalPanelColors.current

    PanelSurfaceCard(accentBorder = streamerMode) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (streamerMode) Icons.Outlined.VisibilityOff else Icons.Outlined.Security,
                    contentDescription = null,
                    tint = if (streamerMode) panelColors.statusOnline else panelColors.primaryAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "STREAMER MODE",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (streamerMode) "FLAG_SECURE Protection Active" else "Standard Window Visibility",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (streamerMode) panelColors.statusOnline else TextSecondary
                    )
                }
            }
            Switch(
                checked = streamerMode,
                onCheckedChange = onToggleStreamerMode,
                modifier = Modifier.testTag("dashboard_streamer_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = panelColors.statusOnline,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = panelColors.cardElevated
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(panelColors.cardElevated.copy(alpha = 0.65f))
                .border(1.dp, panelColors.borderSubtle, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = panelColors.secondaryAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Uses Android's supported FLAG_SECURE window protection on both the app and floating overlay to black out screenshots, screen recordings, and wireless casting. External capture hardware operates outside Android window flags.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun GameLaunchCard(
    title: String,
    packageName: String,
    isInstalled: Boolean,
    installedIcon: ImageBitmap?,
    fallbackDrawableRes: Int,
    onLaunchClick: () -> Unit
) {
    val panelColors = LocalPanelColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onLaunchClick)
            .testTag("launch_$packageName"),
        shape = MaterialTheme.shapes.medium,
        color = panelColors.cardBackground,
        border = BorderStroke(
            1.dp,
            if (isInstalled) panelColors.primaryAccent.copy(alpha = 0.5f) else panelColors.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(panelColors.cardElevated)
                    .border(1.dp, panelColors.borderSubtle, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (installedIcon != null) {
                    Image(
                        bitmap = installedIcon,
                        contentDescription = "$title icon",
                        modifier = Modifier.size(46.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = fallbackDrawableRes),
                        contentDescription = "$title icon",
                        modifier = Modifier.size(54.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isInstalled) "Installed • Ready to Launch" else "Not Installed on Device",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isInstalled) panelColors.statusOnline else panelColors.warning
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isInstalled) panelColors.primaryAccent else panelColors.cardElevated
            ) {
                Text(
                    text = "OPEN",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isInstalled) Color.White else TextSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}
