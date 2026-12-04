package com.example.ui.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AimAssistConfig
import com.example.data.AimControlState
import com.example.data.BodyPartSelection
import com.example.data.PanelSettingsState
import com.example.data.VisualConfig
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class PanelSectionTab(
    val title: String,
    val icon: ImageVector
) {
    AIM_BOT("AIM BOT", Icons.Outlined.CenterFocusStrong),
    VISUALS("VISUALS", Icons.Outlined.Visibility),
    AIM_ASSIST("AIM ASSIST", Icons.Outlined.Tune),
    SETTINGS("SETTINGS", Icons.Outlined.Settings)
}

@Composable
fun FloatingOverlayContent(
    settingsState: PanelSettingsState,
    isMinimized: Boolean,
    maxAvailableWidthDp: Float = 560f,
    armedGameName: String? = null,
    onToggleMinimize: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit = {},
    onToggleAimbot: (Boolean) -> Unit,
    onSelectBodyPart: (BodyPartSelection) -> Unit,
    onAccuracyChange: (Float) -> Unit,
    onUpdateAimControl: ((AimControlState) -> AimControlState) -> Unit,
    onUpdateVisualConfig: ((VisualConfig) -> VisualConfig) -> Unit,
    onUpdateAimAssist: ((AimAssistConfig) -> AimAssistConfig) -> Unit,
    onToggleStreamerMode: (Boolean) -> Unit,
    onScaleChange: (Float) -> Unit
) {
    val panelColors = LocalPanelColors.current
    val overlayAlpha = settingsState.overlayAppearance.alpha.coerceIn(0.45f, 1.0f)
    val scale = settingsState.overlayAppearance.scale.coerceIn(0.75f, 1.25f)

    AnimatedContent(
        targetState = isMinimized,
        label = "overlayMinimizeTransition"
    ) { minimized ->
        if (minimized) {
            Surface(
                modifier = Modifier
                    .size((52f * scale).dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragEnd
                        ) { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                    .clickable(onClick = onToggleMinimize)
                    .testTag("overlay_minimized_logo"),
                shape = CircleShape,
                color = Color(0xFF01000E).copy(alpha = overlayAlpha),
                border = BorderStroke(2.dp, panelColors.primaryAccent),
                shadowElevation = 10.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_rz_logo),
                    contentDescription = "Reopen FF Panel Floating Overlay",
                    modifier = Modifier.clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        } else {
            // Landscape-only compact 16:9 Floating Panel window
            val desiredWidth = 424f * scale
            val safeMaxWidth = (maxAvailableWidthDp - 12f).coerceAtLeast(300f)
            val panelWidthDp = desiredWidth.coerceIn(300f, safeMaxWidth)
            val panelHeightDp = panelWidthDp * 9f / 16f

            var selectedTab by remember { mutableStateOf(PanelSectionTab.AIM_BOT) }

            Surface(
                modifier = Modifier
                    .width(panelWidthDp.dp)
                    .height(panelHeightDp.dp)
                    .testTag("overlay_expanded_panel"),
                shape = RoundedCornerShape(16.dp),
                color = panelColors.voidBackground.copy(alpha = overlayAlpha),
                border = BorderStroke(1.5.dp, panelColors.primaryAccent.copy(alpha = 0.88f)),
                shadowElevation = 14.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Compact Fixed Header (Drag + Direct Frame Resize + Minimize + Close)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(panelColors.cardBackground.copy(alpha = 0.98f))
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = onDragEnd,
                                        onDragCancel = onDragEnd
                                    ) { change, dragAmount ->
                                        change.consume()
                                        onDrag(dragAmount.x, dragAmount.y)
                                    }
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DragIndicator,
                                    contentDescription = "Drag overlay",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Image(
                                    painter = painterResource(id = R.drawable.ic_rz_logo),
                                    contentDescription = "FF Panel Logo",
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = armedGameName?.let { "FF PANEL • $it" } ?: "Created by RZHACKERS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Direct Frame Resize + Minimize + Close (outside Settings tab)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = panelColors.cardElevated,
                                    border = BorderStroke(1.dp, panelColors.borderSubtle)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        IconButton(
                                            onClick = { onScaleChange((scale - 0.08f).coerceIn(0.75f, 1.25f)) },
                                            modifier = Modifier
                                                .size(24.dp)
                                                .testTag("overlay_resize_down_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Remove,
                                                contentDescription = "Decrease panel size",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = "${(scale * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = TextPrimary,
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        )
                                        IconButton(
                                            onClick = { onScaleChange((scale + 0.08f).coerceIn(0.75f, 1.25f)) },
                                            modifier = Modifier
                                                .size(24.dp)
                                                .testTag("overlay_resize_up_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "Increase panel size",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = onToggleMinimize,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("overlay_minimize_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Minimize,
                                        contentDescription = "Minimize overlay",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("overlay_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Close overlay",
                                        tint = panelColors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = panelColors.primaryAccent.copy(alpha = 0.45f))

                        // 16:9 Split Workspace: Left Navigation Sidebar + Right Dedicated Section Pane
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            // Left Sidebar Navigation Rail
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .fillMaxHeight()
                                    .background(panelColors.cardBackground.copy(alpha = 0.92f))
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PanelSectionTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { selectedTab = tab }
                                            .testTag("overlay_tab_${tab.name.lowercase()}"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) {
                                            panelColors.primaryAccent.copy(alpha = 0.22f)
                                        } else {
                                            panelColors.cardElevated.copy(alpha = 0.52f)
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 1.2.dp else 0.8.dp,
                                            color = if (selected) panelColors.primaryAccent else panelColors.borderSubtle
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(16.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (selected) panelColors.primaryAccent else Color.Transparent
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.title,
                                                tint = if (selected) panelColors.primaryAccent else TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = tab.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) TextPrimary else TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            VerticalDivider(color = panelColors.borderSubtle)

                            // Right Dedicated Section Content Area
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "panelSectionSwitch"
                                ) { tab ->
                                    when (tab) {
                                        PanelSectionTab.AIM_BOT -> AimBotSectionPane(
                                            aimControl = settingsState.aimControl,
                                            onToggleAimbot = onToggleAimbot,
                                            onSelectBodyPart = onSelectBodyPart,
                                            onAccuracyChange = onAccuracyChange,
                                            onUpdateAimControl = onUpdateAimControl
                                        )

                                        PanelSectionTab.VISUALS -> VisualsSectionPane(
                                            visualConfig = settingsState.visualConfig,
                                            onUpdateVisualConfig = onUpdateVisualConfig
                                        )

                                        PanelSectionTab.AIM_ASSIST -> AimAssistSectionPane(
                                            aimAssist = settingsState.aimAssist,
                                            onUpdateAimAssist = onUpdateAimAssist
                                        )

                                        PanelSectionTab.SETTINGS -> PanelSettingsSectionPane(
                                            streamerMode = settingsState.streamerMode,
                                            onToggleStreamerMode = onToggleStreamerMode
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom-right Corner Drag Resize Handle (Frame-based resize outside Settings)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .size(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(panelColors.cardElevated.copy(alpha = 0.8f))
                            .pointerInput(scale) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val delta = (dragAmount.x + dragAmount.y) / 360f
                                    onScaleChange((scale + delta).coerceIn(0.75f, 1.25f))
                                }
                            }
                            .testTag("overlay_corner_resize_handle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = "Drag corner to resize panel",
                            tint = panelColors.primaryAccent,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AimBotSectionPane(
    aimControl: AimControlState,
    onToggleAimbot: (Boolean) -> Unit,
    onSelectBodyPart: (BodyPartSelection) -> Unit,
    onAccuracyChange: (Float) -> Unit,
    onUpdateAimControl: ((AimControlState) -> AimControlState) -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionPaneHeader(
            title = "AIM BOT",
            subtitle = "Non-functional UI target zone & reticle configuration previews"
        )

        PanelControlSwitchCard(
            title = "AIMBOT INTERFACE",
            description = "Unlocks HEAD / NECK / BODY target preview and accuracy level",
            checked = aimControl.aimbotEnabled,
            onCheckedChange = onToggleAimbot,
            testTag = "overlay_aimbot_switch"
        )

        AnimatedVisibility(
            visible = aimControl.aimbotEnabled,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val zones = listOf(
                    BodyPartSelection.HEAD,
                    BodyPartSelection.NECK,
                    BodyPartSelection.BODY
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Zone chips + Accuracy slider + Anti-Ban badge
                    Column(
                        modifier = Modifier.weight(0.58f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            zones.forEach { zone ->
                                val selected = aimControl.selectedBodyPart == zone
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable { onSelectBodyPart(zone) }
                                        .testTag("overlay_zone_${zone.label.lowercase()}"),
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (selected) panelColors.primaryAccent else panelColors.cardElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) panelColors.primaryAccent else panelColors.borderSubtle
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = zone.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (selected) Color.White else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACCURACY",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${aimControl.accuracy.toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (aimControl.isHighRiskWarning) {
                                    panelColors.statusOffline
                                } else {
                                    panelColors.primaryAccent
                                }
                            )
                        }

                        Slider(
                            value = aimControl.accuracy,
                            onValueChange = onAccuracyChange,
                            valueRange = 0f..100f,
                            modifier = Modifier
                                .height(24.dp)
                                .testTag("overlay_accuracy_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = if (aimControl.isHighRiskWarning) {
                                    panelColors.statusOffline
                                } else {
                                    panelColors.primaryAccent
                                },
                                activeTrackColor = if (aimControl.isHighRiskWarning) {
                                    panelColors.statusOffline
                                } else {
                                    panelColors.primaryAccent
                                }
                            )
                        )

                        AntiBanStatusDisplay(isHighRisk = aimControl.isHighRiskWarning)
                    }

                    // Right: Preserved HEAD / NECK / BODY target zone image preview
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .height(114.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0A0B0F))
                            .border(
                                width = 1.dp,
                                color = if (aimControl.selectedBodyPart != BodyPartSelection.NONE) {
                                    panelColors.primaryAccent.copy(alpha = 0.7f)
                                } else {
                                    panelColors.borderSubtle
                                },
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = aimControl.selectedBodyPart,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "targetBodyPartImageTransition"
                        ) { part ->
                            val drawableRes = when (part) {
                                BodyPartSelection.HEAD -> R.drawable.img_target_head
                                BodyPartSelection.NECK -> R.drawable.img_target_neck
                                BodyPartSelection.BODY -> R.drawable.img_target_body
                                BodyPartSelection.NONE -> null
                            }
                            if (drawableRes != null) {
                                Image(
                                    painter = painterResource(id = drawableRes),
                                    contentDescription = "${part.label} target zone preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Text(
                                    text = "Pick HEAD,\nNECK, or BODY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Additional clean ON/OFF UI preview switches inside AIM BOT
        PanelControlSwitchCard(
            title = "SMOOTH TARGET LOCK",
            description = "UI preview state for smooth reticle motion profile",
            checked = aimControl.smoothTargetLock,
            onCheckedChange = { c -> onUpdateAimControl { it.copy(smoothTargetLock = c) } },
            testTag = "aimbot_smooth_lock_switch"
        )
        PanelControlSwitchCard(
            title = "FOV CIRCLE OVERLAY",
            description = "UI toggle preview for targeting radius ring layout",
            checked = aimControl.fovCirclePreview,
            onCheckedChange = { c -> onUpdateAimControl { it.copy(fovCirclePreview = c) } },
            testTag = "aimbot_fov_circle_switch"
        )
        PanelControlSwitchCard(
            title = "RECOIL STABILIZER PREVIEW",
            description = "Independent vertical control curve preview toggle",
            checked = aimControl.recoilControlPreview,
            onCheckedChange = { c -> onUpdateAimControl { it.copy(recoilControlPreview = c) } },
            testTag = "aimbot_recoil_switch"
        )
    }
}

@Composable
private fun VisualsSectionPane(
    visualConfig: VisualConfig,
    onUpdateVisualConfig: ((VisualConfig) -> VisualConfig) -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SectionPaneHeader(
            title = "VISUALS",
            subtitle = "Independent visual toggles with live HUD sample preview"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left: 6 completely independent toggles
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IndependentVisualToggleRow(
                    label = "ENEMY ESP",
                    checked = visualConfig.espEnabled,
                    testTag = "visual_toggle_esp"
                ) { c -> onUpdateVisualConfig { it.copy(espEnabled = c) } }

                IndependentVisualToggleRow(
                    label = "WHITE BOX",
                    checked = visualConfig.whiteBoxEnabled,
                    testTag = "visual_toggle_whitebox"
                ) { c -> onUpdateVisualConfig { it.copy(whiteBoxEnabled = c) } }

                IndependentVisualToggleRow(
                    label = "LINE",
                    checked = visualConfig.lineEnabled,
                    testTag = "visual_toggle_line"
                ) { c -> onUpdateVisualConfig { it.copy(lineEnabled = c) } }

                IndependentVisualToggleRow(
                    label = "HEALTH",
                    checked = visualConfig.healthEnabled,
                    testTag = "visual_toggle_health"
                ) { c -> onUpdateVisualConfig { it.copy(healthEnabled = c) } }

                IndependentVisualToggleRow(
                    label = "NICKNAME",
                    checked = visualConfig.nicknameEnabled,
                    testTag = "visual_toggle_nickname"
                ) { c -> onUpdateVisualConfig { it.copy(nicknameEnabled = c) } }

                IndependentVisualToggleRow(
                    label = "DISTANCE",
                    checked = visualConfig.distanceEnabled,
                    testTag = "visual_toggle_distance"
                ) { c -> onUpdateVisualConfig { it.copy(distanceEnabled = c) } }
            }

            // Right: Dedicated Tactical Sample Target Preview
            Surface(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .testTag("visuals_live_preview_box"),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF090A0F),
                border = BorderStroke(1.dp, panelColors.borderSubtle)
            ) {
                VisualsSamplePreviewCanvas(visualConfig = visualConfig)
            }
        }
    }
}

@Composable
private fun VisualsSamplePreviewCanvas(visualConfig: VisualConfig) {
    val panelColors = LocalPanelColors.current
    val healthTransition = rememberInfiniteTransition(label = "sampleHealthBarAnim")
    // Smoothly cycles decreasing health (100% -> 24%) and increasing recovery (24% -> 100%)
    val healthFraction by healthTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "healthLevelFraction"
    )

    val anyEnabled = visualConfig.espEnabled ||
        visualConfig.whiteBoxEnabled ||
        visualConfig.lineEnabled ||
        visualConfig.healthEnabled ||
        visualConfig.nicknameEnabled ||
        visualConfig.distanceEnabled

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        // Sample tactical grid & target box + ESP/Line/Left Health Bar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val boxW = size.width * 0.34f
            val boxH = size.height * 0.56f
            val boxLeft = (size.width - boxW) / 2f
            val boxTop = (size.height - boxH) / 2f + 4f
            val boxRight = boxLeft + boxW
            val boxBottom = boxTop + boxH
            val centerX = size.width / 2f

            // Subtle crosshairs grid
            drawLine(
                color = Color.White.copy(alpha = 0.06f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.06f),
                start = Offset(centerX, 0f),
                end = Offset(centerX, size.height),
                strokeWidth = 1f
            )

            // Sample target silhouette (always visible lightly as reference)
            val headRadius = boxW * 0.22f
            drawCircle(
                color = Color(0xFF4B5563).copy(alpha = 0.65f),
                radius = headRadius,
                center = Offset(centerX, boxTop + headRadius + 4f)
            )
            drawRect(
                color = Color(0xFF374151).copy(alpha = 0.55f),
                topLeft = Offset(centerX - boxW * 0.28f, boxTop + headRadius * 2f + 6f),
                size = Size(boxW * 0.56f, boxH - headRadius * 2f - 10f)
            )

            // C. LINE: Tracer line from top center to sample target
            if (visualConfig.lineEnabled) {
                drawLine(
                    color = panelColors.primaryAccent,
                    start = Offset(centerX, 4f),
                    end = Offset(centerX, boxTop),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f), 0f)
                )
            }

            // A. ENEMY ESP: Tactical corner brackets & target reticle indicator
            if (visualConfig.espEnabled) {
                val espColor = Color(0xFF00E5FF)
                val corner = boxW * 0.26f
                val pad = 4f
                val l = boxLeft - pad
                val t = boxTop - pad
                val r = boxRight + pad
                val b = boxBottom + pad
                val sw = 2.6f
                // Top-left
                drawLine(espColor, Offset(l, t), Offset(l + corner, t), sw)
                drawLine(espColor, Offset(l, t), Offset(l, t + corner), sw)
                // Top-right
                drawLine(espColor, Offset(r, t), Offset(r - corner, t), sw)
                drawLine(espColor, Offset(r, t), Offset(r, t + corner), sw)
                // Bottom-left
                drawLine(espColor, Offset(l, b), Offset(l + corner, b), sw)
                drawLine(espColor, Offset(l, b), Offset(l, b - corner), sw)
                // Bottom-right
                drawLine(espColor, Offset(r, b), Offset(r - corner, b), sw)
                drawLine(espColor, Offset(r, b), Offset(r, b - corner), sw)
            }

            // B. WHITE BOX: Crisp white rectangular bounding box around target
            if (visualConfig.whiteBoxEnabled) {
                drawRect(
                    color = Color.White,
                    topLeft = Offset(boxLeft, boxTop),
                    size = Size(boxW, boxH),
                    style = Stroke(width = 2.5f)
                )
            }

            // D. HEALTH: Green health bar positioned strictly to the LEFT of sample target box
            if (visualConfig.healthEnabled) {
                val barWidth = 6f
                val barLeft = (boxLeft - barWidth - 8f).coerceAtLeast(4f)
                // Background track
                drawRect(
                    color = Color(0xFF1F2937),
                    topLeft = Offset(barLeft, boxTop),
                    size = Size(barWidth, boxH)
                )
                // Border
                drawRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(barLeft, boxTop),
                    size = Size(barWidth, boxH),
                    style = Stroke(width = 1f)
                )
                // Animated green fill decreasing & recovering from bottom up
                val fillH = (boxH * healthFraction).coerceIn(4f, boxH)
                drawRect(
                    color = Color(0xFF00E676),
                    topLeft = Offset(barLeft, boxBottom - fillH),
                    size = Size(barWidth, fillH)
                )
            }
        }

        // E. NICKNAME: Sample player name above the preview target
        if (visualConfig.nicknameEnabled) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .testTag("preview_nickname_badge"),
                shape = RoundedCornerShape(4.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Text(
                    text = "PLAYER_01",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // F. DISTANCE: Sample distance indicator beside (right of) the preview target
        if (visualConfig.distanceEnabled) {
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp)
                    .testTag("preview_distance_badge"),
                shape = RoundedCornerShape(4.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Text(
                    text = "24m",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = panelColors.warning,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // Small preview caption at bottom
        Text(
            text = if (anyEnabled) "PREVIEW" else "ALL VISUALS OFF",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = TextMuted,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AimAssistSectionPane(
    aimAssist: AimAssistConfig,
    onUpdateAimAssist: ((AimAssistConfig) -> AimAssistConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        SectionPaneHeader(
            title = "AIM ASSIST",
            subtitle = "Independent assist configuration states (UI preference only)"
        )

        PanelControlSwitchCard(
            title = "AIM ASSIST",
            description = "Master state for assist HUD configuration toggles",
            checked = aimAssist.assistEnabled,
            onCheckedChange = { c -> onUpdateAimAssist { it.copy(assistEnabled = c) } },
            testTag = "aim_assist_master_switch"
        )
        PanelControlSwitchCard(
            title = "CROSSHAIR SNAP PREVIEW",
            description = "Center reticle alignment preference toggle",
            checked = aimAssist.crosshairSnapPreview,
            onCheckedChange = { c -> onUpdateAimAssist { it.copy(crosshairSnapPreview = c) } },
            testTag = "aim_assist_snap_switch"
        )
        PanelControlSwitchCard(
            title = "DRAG SENSITIVITY BOOST",
            description = "Vertical swipe curve UI preference indicator",
            checked = aimAssist.dragSensitivityBoost,
            onCheckedChange = { c -> onUpdateAimAssist { it.copy(dragSensitivityBoost = c) } },
            testTag = "aim_assist_drag_switch"
        )
        PanelControlSwitchCard(
            title = "TOUCH RESPONSE SMOOTHING",
            description = "Independent micro-adjustment UI preference switch",
            checked = aimAssist.touchResponseSmoothing,
            onCheckedChange = { c -> onUpdateAimAssist { it.copy(touchResponseSmoothing = c) } },
            testTag = "aim_assist_smoothing_switch"
        )
    }
}

@Composable
private fun PanelSettingsSectionPane(
    streamerMode: Boolean,
    onToggleStreamerMode: (Boolean) -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionPaneHeader(
            title = "SETTINGS",
            subtitle = "Panel recording visibility control"
        )

        // ONLY Streamer Mode belongs inside the floating panel Settings section
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = panelColors.cardBackground.copy(alpha = 0.92f),
            border = BorderStroke(
                1.dp,
                if (streamerMode) panelColors.statusOnline else panelColors.borderSubtle
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleStreamerMode(!streamerMode) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (streamerMode) Icons.Outlined.VisibilityOff else Icons.Outlined.Security,
                        contentDescription = null,
                        tint = if (streamerMode) panelColors.statusOnline else panelColors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "STREAMER MODE",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (streamerMode) {
                                "FLAG_SECURE Active — Hidden from standard screen recorders"
                            } else {
                                "Normal visibility during screen recording"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (streamerMode) panelColors.statusOnline else TextSecondary
                        )
                    }
                }
                Switch(
                    checked = streamerMode,
                    onCheckedChange = onToggleStreamerMode,
                    modifier = Modifier.testTag("overlay_streamer_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = panelColors.statusOnline,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = panelColors.cardElevated
                    )
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = panelColors.cardElevated.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, panelColors.borderSubtle)
        ) {
            Text(
                text = "When enabled, the panel remains visible and touch-interactive on your device screen while Android FLAG_SECURE hides it from standard MediaProjection recorders and screenshots. System-privileged OEM recorders or external HDMI capture may bypass FLAG_SECURE.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun SectionPaneHeader(title: String, subtitle: String) {
    val panelColors = LocalPanelColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.GpsFixed,
                contentDescription = null,
                tint = panelColors.primaryAccent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PanelControlSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val panelColors = LocalPanelColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(10.dp),
        color = panelColors.cardBackground.copy(alpha = 0.9f),
        border = BorderStroke(
            1.dp,
            if (checked) panelColors.primaryAccent.copy(alpha = 0.7f) else panelColors.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = panelColors.primaryAccent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = panelColors.cardElevated
                )
            )
        }
    }
}

@Composable
private fun IndependentVisualToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val panelColors = LocalPanelColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(8.dp),
        color = if (checked) {
            panelColors.primaryAccent.copy(alpha = 0.14f)
        } else {
            panelColors.cardBackground.copy(alpha = 0.85f)
        },
        border = BorderStroke(
            1.dp,
            if (checked) panelColors.primaryAccent.copy(alpha = 0.75f) else panelColors.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (checked) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = panelColors.primaryAccent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = panelColors.cardElevated
                )
            )
        }
    }
}

@Composable
private fun AntiBanStatusDisplay(isHighRisk: Boolean) {
    val panelColors = LocalPanelColors.current

    if (isHighRisk) {
        val infiniteTransition = rememberInfiniteTransition(label = "banWarningBlink")
        val blinkAlpha by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(420),
                repeatMode = RepeatMode.Reverse
            ),
            label = "blinkAlpha"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(blinkAlpha)
                .testTag("overlay_antiban_warning"),
            shape = RoundedCornerShape(7.dp),
            color = panelColors.statusOffline.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, panelColors.statusOffline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = panelColors.statusOffline,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "WARNING: ACCOUNT CAN BE BANNED!",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = panelColors.statusOffline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overlay_antiban_safe"),
            shape = RoundedCornerShape(7.dp),
            color = panelColors.statusOnline.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, panelColors.statusOnline.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = panelColors.statusOnline,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Anti-Ban! (Visual indicator)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = panelColors.statusOnline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
