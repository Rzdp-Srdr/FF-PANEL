package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.FreeFireEdition
import com.example.data.OverlayLifecycleState
import com.example.di.PanelAppGraph
import com.example.ui.overlay.FloatingOverlayContent
import com.example.ui.theme.FFPanelTheme
import com.example.util.AppLauncherHelper
import com.example.util.ForegroundAppMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var foregroundMonitor: ForegroundAppMonitor

    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var streamerCollectorJob: Job? = null
    private var gameWatcherJob: Job? = null

    private val isMinimizedState = mutableStateOf(false)
    private val maxAvailableWidthDpState = mutableFloatStateOf(560f)

    private var armedEdition: FreeFireEdition? = null
    private var armedPackageName: String? = null
    private var manualPreviewMode: Boolean = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        foregroundMonitor = ForegroundAppMonitor(this)
        updateAvailableWidthDp()
        createNotificationChannel()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateAvailableWidthDp()
        clampCurrentWindowToBounds()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val repository = PanelAppGraph.getRepository(this)
        if (!Settings.canDrawOverlays(this)) {
            repository.setOverlayRunning(false)
            repository.updateOverlayLifecycle(
                OverlayLifecycleState(statusNote = "Overlay permission missing")
            )
            stopSelf()
            return START_NOT_STICKY
        }

        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_MINIMIZE -> {
                isMinimizedState.value = true
                startAsForeground()
                ensureOverlayAttached()
            }

            ACTION_EXPAND -> {
                manualPreviewMode = true
                isMinimizedState.value = false
                startAsForeground()
                ensureOverlayAttached()
                repository.setOverlayRunning(true)
                repository.updateOverlayLifecycle(
                    OverlayLifecycleState(
                        isSessionArmed = armedEdition != null,
                        armedEdition = armedEdition,
                        armedPackageName = armedPackageName,
                        isGameInForeground = false,
                        isOverlayVisible = overlayView != null,
                        hasUsageAccess = foregroundMonitor.hasUsageAccess(),
                        statusNote = "Panel open — drag header to move, use -/+ or corner to resize."
                    )
                )
            }

            ACTION_ARM_GAME_SESSION -> {
                val edition = intent.getStringExtra(EXTRA_EDITION_NAME)?.let { raw ->
                    runCatching { FreeFireEdition.valueOf(raw) }.getOrNull()
                }
                val targetPkg = intent.getStringExtra(EXTRA_TARGET_PACKAGE)
                    ?: edition?.let { AppLauncherHelper.resolveEditionPackage(this, it) }

                armedEdition = edition
                armedPackageName = targetPkg
                manualPreviewMode = false
                isMinimizedState.value = false

                startAsForeground()
                repository.setOverlayRunning(true)

                if (edition != null) {
                    startGameForegroundWatcher(edition, targetPkg)
                } else {
                    ensureOverlayAttached()
                }
            }

            else -> {
                val edition = intent?.getStringExtra(EXTRA_EDITION_NAME)?.let { raw ->
                    runCatching { FreeFireEdition.valueOf(raw) }.getOrNull()
                }
                val targetPkg = intent?.getStringExtra(EXTRA_TARGET_PACKAGE)
                    ?: edition?.let { AppLauncherHelper.resolveEditionPackage(this, it) }

                startAsForeground()
                repository.setOverlayRunning(true)

                if (edition != null && foregroundMonitor.hasUsageAccess()) {
                    armedEdition = edition
                    armedPackageName = targetPkg
                    manualPreviewMode = false
                    startGameForegroundWatcher(edition, targetPkg)
                } else {
                    manualPreviewMode = true
                    ensureOverlayAttached()
                    repository.updateOverlayLifecycle(
                        OverlayLifecycleState(
                            isSessionArmed = edition != null,
                            armedEdition = edition,
                            armedPackageName = targetPkg,
                            isGameInForeground = false,
                            isOverlayVisible = overlayView != null,
                            hasUsageAccess = foregroundMonitor.hasUsageAccess(),
                            statusNote = if (edition != null) {
                                "Overlay active (enable Usage Access for auto-hide outside ${edition.displayName})."
                            } else {
                                "Panel preview active"
                            }
                        )
                    )
                }
            }
        }

        return START_STICKY
    }

    private fun startGameForegroundWatcher(
        edition: FreeFireEdition,
        resolvedPackage: String?
    ) {
        gameWatcherJob?.cancel()
        val repository = PanelAppGraph.getRepository(this)
        foregroundMonitor.reset(initialForegroundPackage = resolvedPackage)

        gameWatcherJob = serviceScope.launch {
            var lastNotificationGameState: Boolean? = null
            // Brief grace window right as Android transitions into the newly launched game Activity
            delay(450L)

            while (isActive) {
                val hasUsage = foregroundMonitor.hasUsageAccess()
                if (!hasUsage) {
                    if (!manualPreviewMode) {
                        detachOverlayView()
                    }
                    repository.updateOverlayLifecycle(
                        OverlayLifecycleState(
                            isSessionArmed = true,
                            armedEdition = edition,
                            armedPackageName = resolvedPackage,
                            isGameInForeground = false,
                            isOverlayVisible = overlayView != null,
                            hasUsageAccess = false,
                            statusNote = "Usage Access required for automatic game foreground detection. Grant Usage Access in Settings or tap Show Panel in notification."
                        )
                    )
                    if (lastNotificationGameState != false) {
                        lastNotificationGameState = false
                        updateForegroundNotification(
                            title = "Waiting for Usage Access",
                            text = "Grant Usage Access to auto-show panel inside ${edition.displayName}.",
                            includeGrantUsageAction = true
                        )
                    }
                    delay(1_800L)
                    continue
                }

                val gameInForeground = foregroundMonitor.isTargetGameForeground(edition, resolvedPackage)
                if (gameInForeground == true) {
                    manualPreviewMode = false
                    ensureOverlayAttached()
                    repository.updateOverlayLifecycle(
                        OverlayLifecycleState(
                            isSessionArmed = true,
                            armedEdition = edition,
                            armedPackageName = resolvedPackage,
                            isGameInForeground = true,
                            isOverlayVisible = overlayView != null,
                            hasUsageAccess = true,
                            statusNote = "Panel active inside ${edition.displayName}"
                        )
                    )
                    if (lastNotificationGameState != true) {
                        lastNotificationGameState = true
                        updateForegroundNotification(
                            title = "FF Panel Active • ${edition.displayName}",
                            text = "Showing panel while ${edition.displayName} is in foreground.",
                            includeGrantUsageAction = false
                        )
                    }
                } else if (gameInForeground == false && !manualPreviewMode) {
                    detachOverlayView()
                    repository.updateOverlayLifecycle(
                        OverlayLifecycleState(
                            isSessionArmed = true,
                            armedEdition = edition,
                            armedPackageName = resolvedPackage,
                            isGameInForeground = false,
                            isOverlayVisible = false,
                            hasUsageAccess = true,
                            statusNote = "Standby — panel hidden while outside ${edition.displayName}"
                        )
                    )
                    if (lastNotificationGameState != false) {
                        lastNotificationGameState = false
                        updateForegroundNotification(
                            title = "FF Panel Standby",
                            text = "Hidden outside game. Reopen ${edition.displayName} to restore.",
                            includeGrantUsageAction = false
                        )
                    }
                }

                val pollInterval = if (repository.state.value.batteryFriendlyMode) 1_600L else 850L
                delay(pollInterval)
            }
        }
    }

    private fun startAsForeground() {
        val notification = buildNotification(
            title = getString(R.string.overlay_notification_title),
            text = armedEdition?.let { "Armed for ${it.displayName}. Tap to open dashboard." }
                ?: getString(R.string.overlay_notification_text),
            includeGrantUsageAction = armedEdition != null && !foregroundMonitor.hasUsageAccess()
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateForegroundNotification(
        title: String,
        text: String,
        includeGrantUsageAction: Boolean
    ) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(
            NOTIFICATION_ID,
            buildNotification(title, text, includeGrantUsageAction)
        )
    }

    private fun ensureOverlayAttached() {
        if (overlayView != null) return
        updateAvailableWidthDp()

        val repository = PanelAppGraph.getRepository(this)
        val currentState = repository.state.value
        val initialStreamer = currentState.streamerMode
        val savedAppearance = currentState.overlayAppearance

        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - 80).coerceAtLeast(100)
        val maxY = (metrics.heightPixels - 80).coerceAtLeast(100)

        val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            if (initialStreamer) baseFlags or WindowManager.LayoutParams.FLAG_SECURE else baseFlags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = savedAppearance.posX.coerceIn(0, maxX)
            y = savedAppearance.posY.coerceIn(0, maxY)
        }
        layoutParams = params

        val owner = OverlayLifecycleOwner().apply {
            onCreate()
            onStart()
        }
        lifecycleOwner = owner

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setContent {
                val state by repository.state.collectAsState()
                val minimized by isMinimizedState
                val maxWidthDp by maxAvailableWidthDpState

                FFPanelTheme(themeConfig = state.themeConfig) {
                    FloatingOverlayContent(
                        settingsState = state,
                        isMinimized = minimized,
                        maxAvailableWidthDp = maxWidthDp,
                        armedGameName = armedEdition?.displayName,
                        onToggleMinimize = { isMinimizedState.value = !isMinimizedState.value },
                        onClose = { stopSelf() },
                        onDrag = { dx, dy -> updateWindowPosition(dx, dy) },
                        onDragEnd = { persistCurrentWindowPosition() },
                        onToggleAimbot = { enabled ->
                            serviceScope.launch { repository.setAimbotEnabled(enabled) }
                        },
                        onSelectBodyPart = { part ->
                            serviceScope.launch { repository.selectBodyPart(part) }
                        },
                        onAccuracyChange = { accuracy ->
                            serviceScope.launch { repository.setAccuracy(accuracy) }
                        },
                        onUpdateAimControl = { transform ->
                            serviceScope.launch { repository.updateAimControl(transform) }
                        },
                        onUpdateVisualConfig = { transform ->
                            serviceScope.launch { repository.updateVisualConfig(transform) }
                        },
                        onUpdateAimAssist = { transform ->
                            serviceScope.launch { repository.updateAimAssist(transform) }
                        },
                        onToggleStreamerMode = { enabled ->
                            serviceScope.launch { repository.setStreamerMode(enabled) }
                        },
                        onScaleChange = { scale ->
                            serviceScope.launch { repository.updateOverlayAppearance(scale = scale) }
                        }
                    )
                }
            }
        }

        overlayView = composeView
        runCatching {
            windowManager.addView(composeView, params)
        }.onFailure {
            detachOverlayView()
            stopSelf()
            return
        }

        streamerCollectorJob?.cancel()
        streamerCollectorJob = serviceScope.launch {
            repository.state
                .map { it.streamerMode }
                .distinctUntilChanged()
                .collect { streamerEnabled ->
                    val view = overlayView ?: return@collect
                    val currentParams = layoutParams ?: return@collect
                    if (streamerEnabled) {
                        currentParams.flags = currentParams.flags or WindowManager.LayoutParams.FLAG_SECURE
                    } else {
                        currentParams.flags = currentParams.flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
                    }
                    runCatching {
                        windowManager.updateViewLayout(view, currentParams)
                    }
                }
        }
    }

    private fun detachOverlayView() {
        persistCurrentWindowPosition()
        streamerCollectorJob?.cancel()
        streamerCollectorJob = null
        overlayView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        overlayView = null
        layoutParams = null
        lifecycleOwner?.onStop()
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private fun updateWindowPosition(dx: Float, dy: Float) {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - 80).coerceAtLeast(100)
        val maxY = (metrics.heightPixels - 80).coerceAtLeast(100)

        params.x = (params.x + dx.roundToInt()).coerceIn(0, maxX)
        params.y = (params.y + dy.roundToInt()).coerceIn(0, maxY)
        runCatching {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun clampCurrentWindowToBounds() {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - 80).coerceAtLeast(100)
        val maxY = (metrics.heightPixels - 80).coerceAtLeast(100)

        params.x = params.x.coerceIn(0, maxX)
        params.y = params.y.coerceIn(0, maxY)
        runCatching {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun persistCurrentWindowPosition() {
        val params = layoutParams ?: return
        val repository = PanelAppGraph.getRepository(this)
        serviceScope.launch {
            repository.updateOverlayPosition(params.x, params.y)
        }
    }

    private fun updateAvailableWidthDp() {
        val metrics = resources.displayMetrics
        val density = metrics.density.coerceAtLeast(1f)
        maxAvailableWidthDpState.floatValue = metrics.widthPixels / density
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.overlay_service_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.overlay_service_channel_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(
        title: String,
        text: String,
        includeGrantUsageAction: Boolean
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Stop Panel", stopIntent)

        if (includeGrantUsageAction) {
            val usageIntent = PendingIntent.getActivity(
                this,
                2,
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(0, "Usage Access", usageIntent)
        } else if (armedEdition != null) {
            val showManualIntent = PendingIntent.getService(
                this,
                3,
                Intent(this, OverlayService::class.java).apply { action = ACTION_EXPAND },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(0, "Show Panel", showManualIntent)
        }

        return builder.build()
    }

    override fun onDestroy() {
        gameWatcherJob?.cancel()
        val repository = PanelAppGraph.getRepository(this)
        detachOverlayView()
        repository.setOverlayRunning(false)
        repository.updateOverlayLifecycle(OverlayLifecycleState())
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.action.OVERLAY_START"
        const val ACTION_STOP = "com.example.action.OVERLAY_STOP"
        const val ACTION_MINIMIZE = "com.example.action.OVERLAY_MINIMIZE"
        const val ACTION_EXPAND = "com.example.action.OVERLAY_EXPAND"
        const val ACTION_ARM_GAME_SESSION = "com.example.action.OVERLAY_ARM_GAME_SESSION"

        const val EXTRA_EDITION_NAME = "extra_edition_name"
        const val EXTRA_TARGET_PACKAGE = "extra_target_package"

        private const val CHANNEL_ID = "ff_panel_overlay_channel"
        private const val NOTIFICATION_ID = 6081
    }
}
