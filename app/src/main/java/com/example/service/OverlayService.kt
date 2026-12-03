package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.di.PanelAppGraph
import com.example.ui.overlay.FloatingOverlayContent
import com.example.ui.theme.FFPanelTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null

    private val isMinimizedState = mutableStateOf(false)

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MINIMIZE -> isMinimizedState.value = true
            ACTION_EXPAND -> isMinimizedState.value = false
            else -> Unit
        }

        if (!Settings.canDrawOverlays(this)) {
            PanelAppGraph.getRepository(this).setOverlayRunning(false)
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground()
        ensureOverlayAttached()
        PanelAppGraph.getRepository(this).setOverlayRunning(true)

        return START_STICKY
    }

    private fun startAsForeground() {
        val notification = buildNotification()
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

    private fun ensureOverlayAttached() {
        if (overlayView != null) return

        val repository = PanelAppGraph.getRepository(this)
        val initialStreamer = repository.state.value.streamerMode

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
            x = 32
            y = 160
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

                FFPanelTheme(themeConfig = state.themeConfig) {
                    FloatingOverlayContent(
                        settingsState = state,
                        isMinimized = minimized,
                        onToggleMinimize = { isMinimizedState.value = !isMinimizedState.value },
                        onClose = { stopSelf() },
                        onDrag = { dx, dy -> updateWindowPosition(dx, dy) },
                        onToggleAimbot = { enabled ->
                            serviceScope.launch { repository.setAimbotEnabled(enabled) }
                        },
                        onSelectBodyPart = { part ->
                            serviceScope.launch { repository.selectBodyPart(part) }
                        },
                        onAccuracyChange = { accuracy ->
                            serviceScope.launch { repository.setAccuracy(accuracy) }
                        },
                        onUpdateVisualConfig = { transform ->
                            serviceScope.launch { repository.updateVisualConfig(transform) }
                        },
                        onToggleStreamerMode = { enabled ->
                            serviceScope.launch { repository.setStreamerMode(enabled) }
                        },
                        onAlphaChange = { alpha ->
                            serviceScope.launch { repository.updateOverlayAppearance(alpha = alpha) }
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
            stopSelf()
            return
        }

        serviceScope.launch {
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

    private fun buildNotification(): Notification {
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

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Stop Panel", stopIntent)
            .build()
    }

    override fun onDestroy() {
        PanelAppGraph.getRepository(this).setOverlayRunning(false)
        overlayView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        overlayView = null
        lifecycleOwner?.onStop()
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.action.OVERLAY_START"
        const val ACTION_STOP = "com.example.action.OVERLAY_STOP"
        const val ACTION_MINIMIZE = "com.example.action.OVERLAY_MINIMIZE"
        const val ACTION_EXPAND = "com.example.action.OVERLAY_EXPAND"

        private const val CHANNEL_ID = "ff_panel_overlay_channel"
        private const val NOTIFICATION_ID = 6081
    }
}
