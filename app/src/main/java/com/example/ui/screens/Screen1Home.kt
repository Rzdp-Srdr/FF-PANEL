package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PanelSettingsState
import com.example.shizuku.ShizukuStatus
import com.example.ui.components.FFPanelLogoBadge
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.components.ShizukuStatusIndicator
import com.example.ui.components.TacticalGridBackdrop
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun Screen1Home(
    settingsState: PanelSettingsState,
    shizukuStatus: ShizukuStatus,
    onStartPanelClick: () -> Unit,
    onShizukuStatusClick: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = panelColors.voidBackground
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
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 620.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Hero Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        panelColors.primaryAccent.copy(alpha = 0.55f),
                                        panelColors.borderSubtle
                                    )
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_esports_hero_1796295819105),
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop,
                            alpha = 0.35f
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            panelColors.voidBackground.copy(alpha = 0.55f),
                                            panelColors.cardBackground.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FFPanelLogoBadge(size = 82.dp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "FF PANEL",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )

                            Text(
                                text = "BY RX HACKERS",
                                style = MaterialTheme.typography.labelMedium,
                                color = panelColors.primaryAccent
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            ShizukuStatusIndicator(
                                isOnline = shizukuStatus.isServiceOnline,
                                animationsEnabled = settingsState.animationsEnabled,
                                batteryFriendly = settingsState.batteryFriendlyMode,
                                large = true,
                                onClick = onShizukuStatusClick,
                                modifier = Modifier.testTag("home_shizuku_status")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Middle Section
                    AnimatedVisibility(
                        visible = visible || !settingsState.animationsEnabled,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 })
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "WELCOME TO FF PANEL",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Your gaming utility dashboard. Manage your floating interface, player profile, Streamer Mode, and Free Fire launcher from one place.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            InfoFeatureCard(
                                title = "WHAT WE PROVIDE",
                                icon = Icons.Outlined.AutoAwesomeMosaic,
                                items = listOf(
                                    Icons.Outlined.Layers to "Floating overlay controller.",
                                    Icons.Outlined.Badge to "Saved player display name profile.",
                                    Icons.Outlined.VisibilityOff to "Streamer Mode protection.",
                                    Icons.Outlined.SportsEsports to "Direct Free Fire editions launcher."
                                ),
                                accentBorder = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            InfoFeatureCard(
                                title = "HOW IT WORKS",
                                icon = Icons.Outlined.Route,
                                items = listOf(
                                    null to "1. Verify key & overlay permission.",
                                    null to "2. Set what we should call you (or Skip).",
                                    null to "3. Access clean Main APK dashboard.",
                                    null to "4. Launch standalone Floating Overlay."
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            InfoFeatureCard(
                                title = "REQUIREMENTS",
                                icon = Icons.Outlined.Security,
                                items = listOf(
                                    Icons.Outlined.Layers to "Android overlay permission.",
                                    Icons.Outlined.CheckCircle to "Shizuku (optional)."
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Section - START PANEL Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    panelColors.voidBackground.copy(alpha = 0.96f)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = onStartPanelClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("start_panel_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = panelColors.primaryAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "RETURN TO DASHBOARD",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Return to Dashboard"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoFeatureCard(
    title: String,
    icon: ImageVector,
    items: List<Pair<ImageVector?, String>>,
    accentBorder: Boolean = false
) {
    val panelColors = LocalPanelColors.current
    PanelSurfaceCard(accentBorder = accentBorder) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = panelColors.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items.forEach { (itemIcon, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (itemIcon != null) {
                        Icon(
                            imageVector = itemIcon,
                            contentDescription = null,
                            tint = panelColors.secondaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(panelColors.primaryAccent)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
