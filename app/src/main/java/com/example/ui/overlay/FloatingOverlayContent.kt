package com.example.ui.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.VerifiedUser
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AimControlState
import com.example.data.BodyPartSelection
import com.example.data.PanelSettingsState
import com.example.data.VisualConfig
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FloatingOverlayContent(
    settingsState: PanelSettingsState,
    isMinimized: Boolean,
    onToggleMinimize: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onToggleAimbot: (Boolean) -> Unit,
    onSelectBodyPart: (BodyPartSelection) -> Unit,
    onAccuracyChange: (Float) -> Unit,
    onUpdateVisualConfig: ((VisualConfig) -> VisualConfig) -> Unit,
    onToggleStreamerMode: (Boolean) -> Unit,
    onAlphaChange: (Float) -> Unit,
    onScaleChange: (Float) -> Unit
) {
    val panelColors = LocalPanelColors.current
    val overlayAlpha = settingsState.overlayAppearance.alpha.coerceIn(0.35f, 1.0f)
    val scale = settingsState.overlayAppearance.scale.coerceIn(0.80f, 1.25f)

    AnimatedContent(
        targetState = isMinimized,
        label = "overlayMinimizeTransition"
    ) { minimized ->
        if (minimized) {
            // Minimized Mode: ONLY the draggable RZHACKERS / FF Panel application logo
            Surface(
                modifier = Modifier
                    .size((54f * scale).dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                    .clickable(onClick = onToggleMinimize)
                    .testTag("overlay_minimized_logo"),
                shape = CircleShape,
                color = Color(0xFF000000).copy(alpha = overlayAlpha),
                border = BorderStroke(2.dp, panelColors.primaryAccent),
                shadowElevation = 10.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_rz_logo),
                    contentDescription = "Reopen RZHACKERS Floating Overlay",
                    modifier = Modifier.clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        } else {
            val panelWidth = (306f * scale).dp
            var visualExpanded by remember { mutableStateOf(true) }
            var appearanceExpanded by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier
                    .width(panelWidth)
                    .animateContentSize()
                    .testTag("overlay_expanded_panel"),
                shape = RoundedCornerShape(18.dp),
                color = panelColors.voidBackground.copy(alpha = overlayAlpha),
                border = BorderStroke(1.5.dp, panelColors.primaryAccent.copy(alpha = 0.88f)),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. FIXED HEADER (Pinned, does NOT scroll)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(panelColors.cardBackground.copy(alpha = 0.98f))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount.x, dragAmount.y)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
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
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_rz_logo),
                                contentDescription = "RZHACKERS Logo",
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Created by RZHACKERS",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleMinimize,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("overlay_minimize_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Minimize,
                                    contentDescription = "Minimize overlay",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("overlay_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close overlay",
                                    tint = panelColors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = panelColors.primaryAccent.copy(alpha = 0.45f))

                    // Scrollable Single-Overlay Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = (430f * scale).dp)
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 2. AIM CONTROL
                        AimControlSection(
                            aimControl = settingsState.aimControl,
                            onToggleAimbot = onToggleAimbot,
                            onSelectBodyPart = onSelectBodyPart,
                            onAccuracyChange = onAccuracyChange
                        )

                        // 6. TRAINING SIMULATION STATUS
                        TrainingSimulationStatusCard(
                            aimControl = settingsState.aimControl
                        )

                        // 7. VISUAL SETTINGS TOGGLES
                        OverlayCollapsibleSection(
                            title = "VISUAL SETTINGS",
                            expanded = visualExpanded,
                            onToggle = { visualExpanded = !visualExpanded }
                        ) {
                            val vc = settingsState.visualConfig
                            OverlayToggleItem("ESP", vc.espEnabled) { c ->
                                onUpdateVisualConfig { it.copy(espEnabled = c) }
                            }
                            OverlayToggleItem("White Box", vc.whiteBoxEnabled) { c ->
                                onUpdateVisualConfig { it.copy(whiteBoxEnabled = c) }
                            }
                            OverlayToggleItem("HP Display", vc.hpDisplayEnabled) { c ->
                                onUpdateVisualConfig { it.copy(hpDisplayEnabled = c) }
                            }
                            OverlayToggleItem("Gun Information", vc.gunInfoEnabled) { c ->
                                onUpdateVisualConfig { it.copy(gunInfoEnabled = c) }
                            }
                            OverlayToggleItem("Position Information", vc.positionInfoEnabled) { c ->
                                onUpdateVisualConfig { it.copy(positionInfoEnabled = c) }
                            }
                            OverlayToggleItem("Player Information", vc.playerInfoEnabled) { c ->
                                onUpdateVisualConfig { it.copy(playerInfoEnabled = c) }
                            }
                        }

                        // Streamer Mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = panelColors.cardBackground.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                if (settingsState.streamerMode) panelColors.statusOnline else panelColors.borderSubtle
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleStreamerMode(!settingsState.streamerMode) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "STREAMER MODE",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (settingsState.streamerMode) "FLAG_SECURE Enabled" else "Normal Visibility",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (settingsState.streamerMode) panelColors.statusOnline else TextSecondary
                                    )
                                }
                                Switch(
                                    checked = settingsState.streamerMode,
                                    onCheckedChange = onToggleStreamerMode,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = panelColors.statusOnline,
                                        uncheckedThumbColor = TextSecondary,
                                        uncheckedTrackColor = panelColors.cardElevated
                                    )
                                )
                            }
                        }

                        // Overlay Appearance Configuration
                        OverlayCollapsibleSection(
                            title = "OVERLAY APPEARANCE",
                            expanded = appearanceExpanded,
                            onToggle = { appearanceExpanded = !appearanceExpanded }
                        ) {
                            Text(
                                text = "Transparency: ${(settingsState.overlayAppearance.alpha * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Slider(
                                value = settingsState.overlayAppearance.alpha,
                                onValueChange = onAlphaChange,
                                valueRange = 0.35f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = panelColors.primaryAccent,
                                    activeTrackColor = panelColors.primaryAccent
                                )
                            )
                            Text(
                                text = "Size: ${String.format("%.2fx", settingsState.overlayAppearance.scale)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Slider(
                                value = settingsState.overlayAppearance.scale,
                                onValueChange = onScaleChange,
                                valueRange = 0.80f..1.25f,
                                colors = SliderDefaults.colors(
                                    thumbColor = panelColors.primaryAccent,
                                    activeTrackColor = panelColors.primaryAccent
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AimControlSection(
    aimControl: AimControlState,
    onToggleAimbot: (Boolean) -> Unit,
    onSelectBodyPart: (BodyPartSelection) -> Unit,
    onAccuracyChange: (Float) -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(panelColors.cardBackground.copy(alpha = 0.92f))
            .border(
                width = 1.dp,
                color = if (aimControl.aimbotEnabled) panelColors.primaryAccent.copy(alpha = 0.7f) else panelColors.borderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .animateContentSize()
            .padding(10.dp)
    ) {
        // Section Header + AIMBOT Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AIM CONTROL",
                    style = MaterialTheme.typography.labelMedium,
                    color = panelColors.primaryAccent
                )
                Text(
                    text = "Visual Aim-Training Interface",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(panelColors.cardElevated.copy(alpha = 0.8f))
                .clickable { onToggleAimbot(!aimControl.aimbotEnabled) }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CenterFocusStrong,
                    contentDescription = null,
                    tint = if (aimControl.aimbotEnabled) panelColors.primaryAccent else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AIMBOT",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Switch(
                checked = aimControl.aimbotEnabled,
                onCheckedChange = onToggleAimbot,
                modifier = Modifier.testTag("overlay_aimbot_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = panelColors.primaryAccent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = panelColors.voidBackground
                )
            )
        }

        // Dependent controls hidden & reset when AIMBOT is OFF
        AnimatedVisibility(
            visible = aimControl.aimbotEnabled,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(color = panelColors.borderSubtle.copy(alpha = 0.7f))

                // 3. BODY PART SELECTION (HEAD -> Image 5, NECK -> Image 6, BODY -> Image 7)
                Text(
                    text = "BODY PART SELECTION",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )

                val zones = listOf(
                    BodyPartSelection.HEAD,
                    BodyPartSelection.NECK,
                    BodyPartSelection.BODY
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    zones.forEach { zone ->
                        val selected = aimControl.selectedBodyPart == zone
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectBodyPart(zone) }
                                .testTag("overlay_zone_${zone.label.lowercase()}"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) panelColors.primaryAccent else panelColors.cardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) panelColors.primaryAccent else panelColors.borderSubtle
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = zone.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Target Image Preview (Images 5, 6, 7)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A0B0F))
                        .border(
                            width = 1.dp,
                            color = if (aimControl.selectedBodyPart != BodyPartSelection.NONE) {
                                panelColors.primaryAccent.copy(alpha = 0.6f)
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(
                                text = "Select HEAD, NECK, or BODY\nto preview target zone",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                // 4. ACCURACY CONTROL (0–100%, default 50%)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACCURACY",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${aimControl.accuracy.toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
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
                    modifier = Modifier.testTag("overlay_accuracy_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = if (aimControl.isHighRiskWarning) panelColors.statusOffline else panelColors.primaryAccent,
                        activeTrackColor = if (aimControl.isHighRiskWarning) panelColors.statusOffline else panelColors.primaryAccent
                    )
                )

                Text(
                    text = "Visual training slider value only",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                // 5. ANTI-BAN STATUS DISPLAY
                AntiBanStatusDisplay(isHighRisk = aimControl.isHighRiskWarning)
            }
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
            targetValue = 0.22f,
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
            shape = RoundedCornerShape(10.dp),
            color = panelColors.statusOffline.copy(alpha = 0.16f),
            border = BorderStroke(1.5.dp, panelColors.statusOffline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = panelColors.statusOffline,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "WARNING: YOUR ACCOUNT CAN BE BANNED!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = panelColors.statusOffline
                    )
                    Text(
                        text = "Visual warning indicator only.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overlay_antiban_safe"),
            shape = RoundedCornerShape(10.dp),
            color = panelColors.statusOnline.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, panelColors.statusOnline.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = panelColors.statusOnline,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Anti-Ban!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = panelColors.statusOnline
                    )
                    Text(
                        text = "Visual status indicator only — no enforcement protection.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainingSimulationStatusCard(aimControl: AimControlState) {
    val panelColors = LocalPanelColors.current
    val statusText = when {
        !aimControl.aimbotEnabled -> "Standby (Disabled)"
        aimControl.selectedBodyPart == BodyPartSelection.NONE -> "Active (Select Target Zone)"
        else -> "Active • ${aimControl.selectedBodyPart.label} Training"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(panelColors.cardBackground.copy(alpha = 0.9f))
            .border(1.dp, panelColors.borderSubtle, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "TRAINING SIMULATION STATUS",
            style = MaterialTheme.typography.labelMedium,
            color = panelColors.primaryAccent
        )
        StatusRow("Accuracy", "${aimControl.accuracy.toInt()}%")
        StatusRow("Body Part", aimControl.selectedBodyPart.label)
        StatusRow("Status", statusText)
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OverlayCollapsibleSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val panelColors = LocalPanelColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(panelColors.cardBackground.copy(alpha = 0.88f))
            .border(1.dp, panelColors.borderSubtle, RoundedCornerShape(12.dp))
            .animateContentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = panelColors.primaryAccent
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = panelColors.borderSubtle.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun OverlayToggleItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val panelColors = LocalPanelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = panelColors.primaryAccent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = panelColors.cardElevated
            )
        )
    }
}
