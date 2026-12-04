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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FreeFireEdition
import com.example.data.PanelSettingsState
import com.example.data.UserSessionState
import com.example.ui.components.FFPanelLogoBadge
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StartPanelAndGameHeroCard(
    settingsState: PanelSettingsState,
    hasOverlayPermission: Boolean,
    hasUsageAccess: Boolean,
    onStartPanelAndGame: () -> Unit,
    onChangeSavedGame: () -> Unit,
    onStopPanel: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    val gameSel = settingsState.gameSelection
    val lifecycle = settingsState.overlayLifecycle

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = panelColors.cardBackground.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                listOf(
                    panelColors.primaryAccent.copy(alpha = 0.85f),
                    panelColors.secondaryAccent.copy(alpha = 0.35f)
                )
            )
        ),
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            panelColors.primaryAccent.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (lifecycle.isSessionArmed || settingsState.overlayRunning) {
                        panelColors.statusOnline.copy(alpha = 0.14f)
                    } else {
                        panelColors.primaryAccent.copy(alpha = 0.14f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (lifecycle.isSessionArmed || settingsState.overlayRunning) {
                            panelColors.statusOnline
                        } else {
                            panelColors.primaryAccent.copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SportsEsports,
                            contentDescription = null,
                            tint = if (lifecycle.isSessionArmed || settingsState.overlayRunning) {
                                panelColors.statusOnline
                            } else {
                                panelColors.primaryAccent
                            },
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                lifecycle.isOverlayVisible -> "ACTIVE IN ${lifecycle.armedEdition?.displayName ?: "GAME"}"
                                lifecycle.isSessionArmed -> "WATCHING FOR ${lifecycle.armedEdition?.displayName ?: "GAME"}"
                                else -> "READY TO LAUNCH"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (lifecycle.isSessionArmed || settingsState.overlayRunning) {
                                panelColors.statusOnline
                            } else {
                                panelColors.primaryAccent
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "START YOUR PANEL & GAME",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "WIN YOUR BATTLE. PLAY YOUR WAY.",
                    style = MaterialTheme.typography.labelLarge,
                    color = panelColors.secondaryAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                if (!hasOverlayPermission) {
                    Button(
                        onClick = onRequestOverlayPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .height(58.dp)
                            .testTag("grant_overlay_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = panelColors.warning,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(
                            text = "ENABLE OVERLAY PERMISSION",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onStartPanelAndGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .height(60.dp)
                            .testTag("start_panel_and_game_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = panelColors.primaryAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START YOUR PANEL & GAME",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (gameSel.rememberMyChoice && gameSel.selectedEdition != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onChangeSavedGame)
                            .testTag("change_remembered_game_chip"),
                        shape = RoundedCornerShape(50),
                        color = panelColors.cardElevated,
                        border = BorderStroke(1.dp, panelColors.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saved: ${gameSel.selectedEdition.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = "Change saved game",
                                tint = panelColors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Change",
                                style = MaterialTheme.typography.labelMedium,
                                color = panelColors.primaryAccent
                            )
                        }
                    }
                }

                if (lifecycle.isSessionArmed || settingsState.overlayRunning) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onStopPanel,
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("stop_armed_panel_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, panelColors.statusOffline.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Stop,
                            contentDescription = null,
                            tint = panelColors.statusOffline,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "STOP ACTIVE PANEL SESSION",
                            style = MaterialTheme.typography.labelMedium,
                            color = panelColors.statusOffline
                        )
                    }
                }

                if (!hasUsageAccess) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tip: Grant Usage Access below so the panel hides automatically when you exit the game.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun GameLifecycleStatusCard(
    settingsState: PanelSettingsState,
    hasUsageAccess: Boolean,
    shizukuOnline: Boolean,
    onRequestUsageAccess: () -> Unit,
    onPreviewPanelNow: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    val lifecycle = settingsState.overlayLifecycle

    PanelSurfaceCard {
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
                    text = "GAME LIFECYCLE DETECTION",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (hasUsageAccess) {
                    panelColors.statusOnline.copy(alpha = 0.14f)
                } else {
                    panelColors.warning.copy(alpha = 0.14f)
                },
                border = BorderStroke(
                    1.dp,
                    if (hasUsageAccess) panelColors.statusOnline else panelColors.warning
                )
            ) {
                Text(
                    text = if (hasUsageAccess) "AUTO-DETECT READY" else "USAGE ACCESS OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasUsageAccess) panelColors.statusOnline else panelColors.warning,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when {
                hasUsageAccess && lifecycle.isSessionArmed ->
                    lifecycle.statusNote
                hasUsageAccess ->
                    "Usage Access enabled. The floating panel shows only while your selected game is in the foreground and hides automatically on Home or other apps."
                shizukuOnline ->
                    "Shizuku is connected, but Android still requires Usage Access permission for reliable third-party foreground app tracking across all Android 10–16 devices."
                else ->
                    "Grant Usage Access so FF Panel can detect when your selected game enters or exits the foreground. Without it, Android blocks background app detection."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!hasUsageAccess) {
                OutlinedButton(
                    onClick = onRequestUsageAccess,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("grant_usage_access_btn"),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, panelColors.warning.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = "GRANT USAGE ACCESS",
                        style = MaterialTheme.typography.labelMedium,
                        color = panelColors.warning
                    )
                }
            }
            OutlinedButton(
                onClick = onPreviewPanelNow,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("preview_landscape_panel_btn"),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "OPEN PANEL",
                    style = MaterialTheme.typography.labelMedium,
                    color = panelColors.primaryAccent
                )
            }
        }
    }
}

data class GameChoiceItem(
    val edition: FreeFireEdition,
    val isInstalled: Boolean,
    val installedIcon: ImageBitmap?,
    val fallbackRes: Int
)

@Composable
fun GameSelectionBottomSheetContent(
    games: List<GameChoiceItem>,
    selectedEdition: FreeFireEdition?,
    rememberMyChoice: Boolean,
    onSelectEdition: (FreeFireEdition) -> Unit,
    onRememberChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirmLaunch: () -> Unit
) {
    val panelColors = LocalPanelColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .testTag("game_selection_bottom_sheet"),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = panelColors.cardBackground,
        border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.55f)),
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(panelColors.borderSubtle)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WHICH GAME DO YOU PLAY?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Select your Free Fire edition to launch game and arm panel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_game_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close game selector",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                games.forEach { item ->
                    val isSelected = selectedEdition == item.edition
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectEdition(item.edition) }
                            .testTag("sheet_game_${item.edition.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            panelColors.primaryAccent.copy(alpha = 0.14f)
                        } else {
                            panelColors.cardElevated.copy(alpha = 0.72f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) panelColors.primaryAccent else panelColors.borderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(panelColors.voidBackground)
                                    .border(1.dp, panelColors.borderSubtle, RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.installedIcon != null) {
                                    Image(
                                        bitmap = item.installedIcon,
                                        contentDescription = "${item.edition.displayName} icon",
                                        modifier = Modifier.size(46.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = item.fallbackRes),
                                        contentDescription = "${item.edition.displayName} icon",
                                        modifier = Modifier.size(46.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.edition.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (item.isInstalled) {
                                        "Installed • Ready to launch"
                                    } else {
                                        "Not installed on device"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isInstalled) panelColors.statusOnline else panelColors.warning
                                )
                            }

                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Filled.CheckCircle
                                } else {
                                    Icons.Outlined.RadioButtonUnchecked
                                },
                                contentDescription = if (isSelected) "Selected" else "Unselected",
                                tint = if (isSelected) panelColors.primaryAccent else TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real ON/OFF Toggle Switch: REMEMBER MY CHOICE
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onRememberChanged(!rememberMyChoice) }
                    .testTag("remember_choice_row"),
                shape = RoundedCornerShape(12.dp),
                color = panelColors.cardElevated.copy(alpha = 0.7f),
                border = BorderStroke(
                    1.dp,
                    if (rememberMyChoice) panelColors.primaryAccent.copy(alpha = 0.65f) else panelColors.borderSubtle
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REMEMBER MY CHOICE",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (rememberMyChoice) {
                                "Auto-launch saved game on Start"
                            } else {
                                "Ask which game each time"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = rememberMyChoice,
                        onCheckedChange = onRememberChanged,
                        modifier = Modifier.testTag("remember_choice_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = panelColors.primaryAccent,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = panelColors.voidBackground
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onConfirmLaunch,
                enabled = selectedEdition != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_launch_game_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = panelColors.primaryAccent,
                    contentColor = Color.White,
                    disabledContainerColor = panelColors.primaryAccent.copy(alpha = 0.3f)
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedEdition != null) {
                        "LAUNCH ${selectedEdition.displayName}"
                    } else {
                        "SELECT A GAME"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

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
                        text = if (streamerMode) "FLAG_SECURE Active (Protected Capture)" else "Normal Capture Visibility",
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
                text = "Keeps the panel visible and interactive on your screen while hiding it from standard MediaProjection recorders and screenshots via FLAG_SECURE. Privileged OEM recorders, ADB scrcpy, or external HDMI capture hardware bypass Android window flags.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
