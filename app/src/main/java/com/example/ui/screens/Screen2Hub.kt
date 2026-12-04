package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.R
import com.example.data.FreeFireEdition
import com.example.data.PanelSettingsState
import com.example.shizuku.ShizukuStatus
import com.example.ui.GameLaunchOutcome
import com.example.ui.MainViewModel
import com.example.ui.Screen2Phase
import com.example.ui.components.FFPanelLogoBadge
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.PanelSurfaceCard
import com.example.ui.components.ShizukuStatusIndicator
import com.example.ui.components.TacticalGridBackdrop
import com.example.ui.theme.LocalPanelColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppLauncherHelper
import kotlinx.coroutines.launch

@Composable
fun Screen2Hub(
    viewModel: MainViewModel,
    phase: Screen2Phase,
    isPreferencesLoaded: Boolean,
    passwordInput: String,
    rememberMeChecked: Boolean,
    isPasswordVisible: Boolean,
    authError: String?,
    displayNameInput: String,
    displayNameError: String?,
    hasOverlayPermission: Boolean,
    hasUsageAccess: Boolean,
    permissionFeedback: String?,
    initStepIndex: Int,
    settingsState: PanelSettingsState,
    shizukuStatus: ShizukuStatus,
    onNavigateToOverview: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToShizuku: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val panelColors = LocalPanelColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isLoaded = isPreferencesLoaded && settingsState.isLoaded

    LaunchedEffect(isLoaded, settingsState.userSession.rememberMeUnlocked) {
        viewModel.onEnterScreen2(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        if (!viewModel.startOverlay(context)) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Display Over Other Apps permission is required.")
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions(context)
                viewModel.refreshShizuku()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun launchOverlayWithOptionalNotificationPermission(expandImmediately: Boolean = false) {
        if (!AppLauncherHelper.hasOverlayPermission(context)) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Please enable Display Over Other Apps permission first.")
            }
            AppLauncherHelper.openOverlayPermissionSettings(context)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !expandImmediately) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val started = if (expandImmediately) {
                viewModel.openOverlayExpanded(context)
            } else {
                viewModel.startOverlay(context)
            }
            if (!started) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Unable to start floating panel without overlay permission.")
                }
            }
        }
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

            if (!isLoaded && phase == Screen2Phase.Auth) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FFPanelLogoBadge(size = 76.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        color = panelColors.primaryAccent,
                        trackColor = panelColors.cardElevated,
                        modifier = Modifier.size(34.dp),
                        strokeWidth = 3.dp
                    )
                }
            } else {
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        if (targetState == Screen2Phase.Dashboard) {
                            (slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetY = { fullHeight -> fullHeight / 2 }
                            ) + fadeIn()) togetherWith fadeOut()
                        } else {
                            fadeIn() togetherWith fadeOut()
                        }
                    },
                    label = "screen2PhaseTransition"
                ) { currentPhase ->
                    when (currentPhase) {
                        Screen2Phase.Auth -> AuthPhaseContent(
                            passwordInput = passwordInput,
                            rememberMeChecked = rememberMeChecked,
                            isPasswordVisible = isPasswordVisible,
                            authError = authError,
                            shizukuOnline = shizukuStatus.isServiceOnline,
                            animationsEnabled = settingsState.animationsEnabled,
                            batteryFriendly = settingsState.batteryFriendlyMode,
                            onPasswordChanged = viewModel::onPasswordChanged,
                            onRememberMeChanged = viewModel::onRememberMeChanged,
                            onToggleVisibility = viewModel::togglePasswordVisibility,
                            onSubmitLogin = { viewModel.submitLogin(context) },
                            onShizukuClick = onNavigateToShizuku
                        )

                        Screen2Phase.PermissionCheck -> PermissionPhaseContent(
                            feedback = permissionFeedback,
                            onEnablePermission = { AppLauncherHelper.openOverlayPermissionSettings(context) },
                            onCheckAgain = {
                                viewModel.evaluateOverlayPermissionAndAdvance(context, showFeedbackIfDenied = true)
                            },
                            onSignOut = { viewModel.signOut(context) }
                        )

                        Screen2Phase.Initializing -> InitializingPhaseContent(
                            messages = viewModel.initMessages,
                            currentIndex = initStepIndex,
                            shizukuOnline = shizukuStatus.isServiceOnline
                        )

                        Screen2Phase.NameSetup -> NameSetupPhaseContent(
                            displayNameInput = displayNameInput,
                            displayNameError = displayNameError,
                            onNameChanged = viewModel::onDisplayNameChanged,
                            onSaveName = { viewModel.submitDisplayName() },
                            onSkip = viewModel::skipDisplayNameSetup
                        )

                        Screen2Phase.Dashboard -> DashboardPhaseContent(
                            viewModel = viewModel,
                            settingsState = settingsState,
                            shizukuStatus = shizukuStatus,
                            hasOverlayPermission = hasOverlayPermission,
                            hasUsageAccess = hasUsageAccess,
                            onPreviewPanelNow = { launchOverlayWithOptionalNotificationPermission(expandImmediately = true) },
                            onStopOverlay = { viewModel.stopOverlay(context) },
                            onRequestOverlayPermission = { AppLauncherHelper.openOverlayPermissionSettings(context) },
                            onRequestUsageAccess = { AppLauncherHelper.openUsageAccessSettings(context) },
                            onSignOut = { viewModel.signOut(context) },
                            onNavigateToOverview = onNavigateToOverview,
                            onNavigateToSettings = onNavigateToSettings,
                            onNavigateToShizuku = onNavigateToShizuku,
                            onShowMessage = { msg ->
                                coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthPhaseContent(
    passwordInput: String,
    rememberMeChecked: Boolean,
    isPasswordVisible: Boolean,
    authError: String?,
    shizukuOnline: Boolean,
    animationsEnabled: Boolean,
    batteryFriendly: Boolean,
    onPasswordChanged: (String) -> Unit,
    onRememberMeChanged: (Boolean) -> Unit,
    onToggleVisibility: () -> Unit,
    onSubmitLogin: () -> Unit,
    onShizukuClick: () -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FF PANEL",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            ShizukuStatusIndicator(
                isOnline = shizukuOnline,
                animationsEnabled = animationsEnabled,
                batteryFriendly = batteryFriendly,
                large = false,
                onClick = onShizukuClick,
                modifier = Modifier.testTag("auth_shizuku_status")
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.widthIn(max = 460.dp)) {
            PanelSurfaceCard(accentBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FFPanelLogoBadge(size = 76.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = panelColors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENTER YOUR KEY",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Enter your 4-digit access key to unlock the FF Panel interface.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = onPasswordChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                        singleLine = true,
                        label = { Text("Enter Your Key") },
                        placeholder = { Text("Enter 4-digit key") },
                        visualTransformation = if (isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onSubmitLogin() }),
                        trailingIcon = {
                            IconButton(
                                onClick = onToggleVisibility,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (isPasswordVisible) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = if (isPasswordVisible) {
                                        "Hide key"
                                    } else {
                                        "Show key"
                                    },
                                    tint = TextSecondary
                                )
                            }
                        },
                        isError = authError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = panelColors.primaryAccent,
                            unfocusedBorderColor = panelColors.borderSubtle,
                            errorBorderColor = panelColors.statusOffline,
                            focusedLabelColor = panelColors.primaryAccent,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = panelColors.primaryAccent
                        )
                    )

                    if (authError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = panelColors.statusOffline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onRememberMeChanged(!rememberMeChecked) }
                            .padding(vertical = 4.dp)
                            .testTag("remember_me_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberMeChecked,
                            onCheckedChange = onRememberMeChanged,
                            modifier = Modifier.testTag("remember_me_checkbox"),
                            colors = CheckboxDefaults.colors(
                                checkedColor = panelColors.primaryAccent,
                                uncheckedColor = TextSecondary,
                                checkmarkColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Remember Me",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Auto-advance past key page until Sign Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    NeonPrimaryButton(
                        text = "UNLOCK PANEL",
                        onClick = onSubmitLogin,
                        testTag = "auth_login_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionPhaseContent(
    feedback: String?,
    onEnablePermission: () -> Unit,
    onCheckAgain: () -> Unit,
    onSignOut: () -> Unit
) {
    val panelColors = LocalPanelColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 480.dp)) {
            PanelSurfaceCard(accentBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(panelColors.warning.copy(alpha = 0.14f))
                            .border(1.5.dp, panelColors.warning, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Overlay Permission Required",
                            tint = panelColors.warning,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "OVERLAY PERMISSION NOT SET",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "To continue, please enable Display Over Other Apps permission for FF Panel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (feedback != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = feedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = panelColors.warning,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    NeonPrimaryButton(
                        text = "ENABLE PERMISSION",
                        onClick = onEnablePermission,
                        testTag = "enable_overlay_permission_btn"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onCheckAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("check_overlay_permission_btn"),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "CHECK AGAIN",
                            style = MaterialTheme.typography.labelLarge,
                            color = panelColors.primaryAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, panelColors.borderSubtle)
                    ) {
                        Text(
                            text = "SIGN OUT",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InitializingPhaseContent(
    messages: List<String>,
    currentIndex: Int,
    shizukuOnline: Boolean
) {
    val panelColors = LocalPanelColors.current
    val progress = ((currentIndex + 1).toFloat() / messages.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 460.dp)) {
            PanelSurfaceCard(accentBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FFPanelLogoBadge(size = 68.dp)

                    Spacer(modifier = Modifier.height(18.dp))

                    CircularProgressIndicator(
                        color = panelColors.primaryAccent,
                        trackColor = panelColors.cardElevated,
                        modifier = Modifier.size(44.dp),
                        strokeWidth = 3.5.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = messages.getOrElse(currentIndex) { "Welcome to FF Panel..." },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = panelColors.primaryAccent,
                        trackColor = panelColors.cardElevated
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        messages.forEachIndexed { idx, msg ->
                            val done = idx < currentIndex
                            val active = idx == currentIndex
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                done -> panelColors.statusOnline
                                                active -> panelColors.primaryAccent
                                                else -> panelColors.borderSubtle
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (done || active) TextPrimary else TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (shizukuOnline) {
                            "Shizuku detected: Online"
                        } else {
                            "Shizuku offline — optional features active"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (shizukuOnline) panelColors.statusOnline else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun NameSetupPhaseContent(
    displayNameInput: String,
    displayNameError: String?,
    onNameChanged: (String) -> Unit,
    onSaveName: () -> Unit,
    onSkip: () -> Unit
) {
    val panelColors = LocalPanelColors.current
    val trimmedPreview = displayNameInput.trim()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.widthIn(max = 460.dp)) {
            PanelSurfaceCard(accentBorder = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FFPanelLogoBadge(size = 64.dp)

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = panelColors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WHAT WOULD WE CALL YOU?",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Set the display name saved on your FF Panel profile, or tap Skip to continue as Guest.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = displayNameInput,
                        onValueChange = onNameChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input_field"),
                        singleLine = true,
                        label = { Text("What would we call you?") },
                        placeholder = { Text("Enter your name or callsign") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onSaveName() }),
                        isError = displayNameError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = panelColors.primaryAccent,
                            unfocusedBorderColor = panelColors.borderSubtle,
                            errorBorderColor = panelColors.statusOffline,
                            focusedLabelColor = panelColors.primaryAccent,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = panelColors.primaryAccent
                        )
                    )

                    if (trimmedPreview.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "It will be saved as: $trimmedPreview",
                            style = MaterialTheme.typography.labelMedium,
                            color = panelColors.statusOnline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_saved_as_preview")
                        )
                    }

                    if (displayNameError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = displayNameError,
                            style = MaterialTheme.typography.bodySmall,
                            color = panelColors.statusOffline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_error_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    NeonPrimaryButton(
                        text = "SAVE & CONTINUE",
                        onClick = onSaveName,
                        testTag = "name_save_button"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("name_skip_button"),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, panelColors.borderSubtle)
                    ) {
                        Text(
                            text = "SKIP",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardPhaseContent(
    viewModel: MainViewModel,
    settingsState: PanelSettingsState,
    shizukuStatus: ShizukuStatus,
    hasOverlayPermission: Boolean,
    hasUsageAccess: Boolean,
    onPreviewPanelNow: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onSignOut: () -> Unit,
    onNavigateToOverview: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToShizuku: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val panelColors = LocalPanelColors.current

    var showGameSheet by remember { mutableStateOf(false) }
    var sheetEdition by remember(settingsState.gameSelection.selectedEdition) {
        mutableStateOf(settingsState.gameSelection.selectedEdition)
    }
    var sheetRememberChoice by remember(settingsState.gameSelection.rememberMyChoice) {
        mutableStateOf(settingsState.gameSelection.rememberMyChoice)
    }

    val ffPackage = remember(context) {
        AppLauncherHelper.resolveEditionPackage(context, FreeFireEdition.FREE_FIRE)
    }
    val ffMaxPackage = remember(context) {
        AppLauncherHelper.resolveEditionPackage(context, FreeFireEdition.FREE_FIRE_MAX)
    }
    val ffIndiaPackage = remember(context) {
        AppLauncherHelper.resolveEditionPackage(context, FreeFireEdition.FREE_FIRE_INDIA)
    }

    val gameChoices = remember(ffPackage, ffMaxPackage, ffIndiaPackage) {
        listOf(
            GameChoiceItem(
                edition = FreeFireEdition.FREE_FIRE,
                isInstalled = ffPackage != null,
                installedIcon = ffPackage?.let { AppLauncherHelper.loadInstalledAppIcon(context, it) },
                fallbackRes = R.drawable.img_game_ff
            ),
            GameChoiceItem(
                edition = FreeFireEdition.FREE_FIRE_MAX,
                isInstalled = ffMaxPackage != null,
                installedIcon = ffMaxPackage?.let { AppLauncherHelper.loadInstalledAppIcon(context, it) },
                fallbackRes = R.drawable.img_game_ffmax
            ),
            GameChoiceItem(
                edition = FreeFireEdition.FREE_FIRE_INDIA,
                isInstalled = ffIndiaPackage != null,
                installedIcon = ffIndiaPackage?.let { AppLauncherHelper.loadInstalledAppIcon(context, it) },
                fallbackRes = R.drawable.img_game_ffindia
            )
        )
    }

    fun executeGameLaunch(edition: FreeFireEdition, rememberChoice: Boolean) {
        when (val outcome = viewModel.launchSelectedGameAndArmPanel(context, edition, rememberChoice)) {
            is GameLaunchOutcome.Launched -> {
                showGameSheet = false
                onShowMessage(outcome.message)
            }
            is GameLaunchOutcome.Error -> {
                onShowMessage(outcome.message)
            }
            GameLaunchOutcome.NeedsOverlayPermission -> {
                showGameSheet = false
                onShowMessage("Enable Display Over Other Apps permission first.")
                onRequestOverlayPermission()
            }
        }
    }

    BackHandler(enabled = showGameSheet) {
        showGameSheet = false
    }

    val backdropBlurModifier = if (showGameSheet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(10.dp)
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(backdropBlurModifier)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 980.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = panelColors.cardBackground.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, panelColors.primaryAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FFPanelLogoBadge(size = 44.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "FF PANEL",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = panelColors.secondaryAccent
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShizukuStatusIndicator(
                                isOnline = shizukuStatus.isServiceOnline,
                                animationsEnabled = settingsState.animationsEnabled,
                                batteryFriendly = settingsState.batteryFriendlyMode,
                                large = false,
                                onClick = onNavigateToShizuku,
                                modifier = Modifier.testTag("dashboard_shizuku_status")
                            )

                            IconButton(
                                onClick = onNavigateToOverview,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(panelColors.cardElevated)
                                    .testTag("dashboard_overview_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "What We Provide",
                                    tint = TextPrimary
                                )
                            }

                            IconButton(
                                onClick = onNavigateToSettings,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(panelColors.cardElevated)
                                    .testTag("dashboard_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Open Settings",
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Prominent Central Launch Card (no permanent 3-game buttons on dashboard)
                StartPanelAndGameHeroCard(
                    settingsState = settingsState,
                    hasOverlayPermission = hasOverlayPermission,
                    hasUsageAccess = hasUsageAccess,
                    onStartPanelAndGame = {
                        val saved = settingsState.gameSelection
                        if (saved.rememberMyChoice && saved.selectedEdition != null) {
                            executeGameLaunch(saved.selectedEdition, true)
                        } else {
                            sheetEdition = saved.selectedEdition
                            sheetRememberChoice = saved.rememberMyChoice
                            showGameSheet = true
                        }
                    },
                    onChangeSavedGame = {
                        sheetEdition = settingsState.gameSelection.selectedEdition
                        sheetRememberChoice = settingsState.gameSelection.rememberMyChoice
                        showGameSheet = true
                    },
                    onStopPanel = onStopOverlay,
                    onRequestOverlayPermission = onRequestOverlayPermission
                )

                // Responsive Profile, Lifecycle Detection & Streamer Cards
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 680.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                UserProfileDashboardCard(
                                    userSession = settingsState.userSession,
                                    onUpdateDisplayName = viewModel::updateDisplayNameFromProfile,
                                    onSignOut = onSignOut
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                GameLifecycleStatusCard(
                                    settingsState = settingsState,
                                    hasUsageAccess = hasUsageAccess,
                                    shizukuOnline = shizukuStatus.isServiceOnline,
                                    onRequestUsageAccess = onRequestUsageAccess,
                                    onPreviewPanelNow = onPreviewPanelNow
                                )
                                StreamerModeDashboardCard(
                                    streamerMode = settingsState.streamerMode,
                                    onToggleStreamerMode = viewModel::setStreamerMode
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            GameLifecycleStatusCard(
                                settingsState = settingsState,
                                hasUsageAccess = hasUsageAccess,
                                shizukuOnline = shizukuStatus.isServiceOnline,
                                onRequestUsageAccess = onRequestUsageAccess,
                                onPreviewPanelNow = onPreviewPanelNow
                            )
                            UserProfileDashboardCard(
                                userSession = settingsState.userSession,
                                onUpdateDisplayName = viewModel::updateDisplayNameFromProfile,
                                onSignOut = onSignOut
                            )
                            StreamerModeDashboardCard(
                                streamerMode = settingsState.streamerMode,
                                onToggleStreamerMode = viewModel::setStreamerMode
                            )
                        }
                    }
                }

                // DEVELOPER INFORMATION
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = panelColors.cardBackground.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, panelColors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CREATED BY RX HACKERS",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val opened = AppLauncherHelper.openUrl(
                                        context,
                                        AppLauncherHelper.INSTAGRAM_URL
                                    )
                                    if (!opened) {
                                        onShowMessage("No browser found to open Instagram.")
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("developer_instagram_link")
                        ) {
                            Text(
                                text = "INSTAGRAM: ",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "@onlybout.raj",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                color = panelColors.primaryAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Scrim + Smooth Bottom-to-Top Game Selection Popup
        AnimatedVisibility(
            visible = showGameSheet,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showGameSheet = false
                    }
            )
        }

        AnimatedVisibility(
            visible = showGameSheet,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { fullHeight -> fullHeight }
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight }
            ) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            GameSelectionBottomSheetContent(
                games = gameChoices,
                selectedEdition = sheetEdition,
                rememberMyChoice = sheetRememberChoice,
                onSelectEdition = { edition -> sheetEdition = edition },
                onRememberChanged = { checked -> sheetRememberChoice = checked },
                onDismiss = { showGameSheet = false },
                onConfirmLaunch = {
                    val target = sheetEdition ?: return@GameSelectionBottomSheetContent
                    executeGameLaunch(target, sheetRememberChoice)
                }
            )
        }
    }
}
