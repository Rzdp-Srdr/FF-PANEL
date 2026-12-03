package com.example.shizuku

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

data class ShizukuStatus(
    val isServiceOnline: Boolean = false,
    val isPermissionGranted: Boolean = false,
    val shouldShowRationale: Boolean = false,
    val apiVersion: Int? = null,
    val uid: Int? = null,
    val isPreV11: Boolean = false,
    val isShizukuAppInstalled: Boolean = false,
    val lastCheckedMillis: Long = System.currentTimeMillis(),
    val statusMessage: String = "Checking Shizuku binder..."
) {
    val privilegeMode: String
        get() = when {
            !isServiceOnline -> "Offline"
            uid == 0 -> "Root (UID 0)"
            uid == 2000 -> "ADB Shell (UID 2000)"
            uid != null -> "Privileged (UID $uid)"
            else -> "Connected"
        }

    val authorizationLabel: String
        get() = when {
            !isServiceOnline -> "Unavailable (Service Offline)"
            isPermissionGranted -> "Authorized"
            else -> "Not Authorized"
        }
}

class ShizukuManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _status = MutableStateFlow(ShizukuStatus())
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private var autoRefreshJob: Job? = null
    private var listenersRegistered = false

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        refreshStatus()
    }

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                refreshStatus(
                    customMessage = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                        "Shizuku permission granted."
                    } else {
                        "Shizuku permission denied by user."
                    }
                )
            }
        }

    init {
        registerListeners()
        refreshStatus()
    }

    fun registerListeners() {
        if (listenersRegistered) return
        runCatching {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
            listenersRegistered = true
        }
    }

    fun startAutoRefresh(isBatteryFriendly: () -> Boolean) {
        if (autoRefreshJob?.isActive == true) return
        autoRefreshJob = scope.launch {
            while (isActive) {
                refreshStatus()
                val intervalMs = if (isBatteryFriendly()) 8_000L else 2_500L
                delay(intervalMs)
            }
        }
    }

    fun refreshStatus(customMessage: String? = null) {
        val installed = isPackageInstalled(SHIZUKU_MANAGER_PACKAGE)
        val binderOnline = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

        if (!binderOnline) {
            _status.value = ShizukuStatus(
                isServiceOnline = false,
                isPermissionGranted = false,
                shouldShowRationale = false,
                apiVersion = null,
                uid = null,
                isPreV11 = false,
                isShizukuAppInstalled = installed,
                lastCheckedMillis = System.currentTimeMillis(),
                statusMessage = customMessage ?: if (installed) {
                    "Shizuku app detected, but service is not running."
                } else {
                    "Shizuku service not detected on device."
                }
            )
            return
        }

        val isPreV11 = runCatching { Shizuku.isPreV11() }.getOrDefault(false)
        val permissionGranted = runCatching {
            if (isPreV11) {
                false
            } else {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }
        }.getOrDefault(false)

        val rationale = runCatching {
            if (!isPreV11 && !permissionGranted) {
                Shizuku.shouldShowRequestPermissionRationale()
            } else {
                false
            }
        }.getOrDefault(false)

        val version = runCatching { Shizuku.getVersion() }.getOrNull()
        val uid = runCatching { Shizuku.getUid() }.getOrNull()

        _status.value = ShizukuStatus(
            isServiceOnline = true,
            isPermissionGranted = permissionGranted,
            shouldShowRationale = rationale,
            apiVersion = version,
            uid = uid,
            isPreV11 = isPreV11,
            isShizukuAppInstalled = installed,
            lastCheckedMillis = System.currentTimeMillis(),
            statusMessage = customMessage ?: if (permissionGranted) {
                "Shizuku binder active and authorized."
            } else {
                "Shizuku binder active. Authorization required."
            }
        )
    }

    fun requestPermission(): Boolean {
        val current = _status.value
        if (!current.isServiceOnline || current.isPreV11) {
            refreshStatus("Cannot request permission while Shizuku service is offline.")
            return false
        }
        return runCatching {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                refreshStatus("Shizuku permission already granted.")
                true
            } else {
                Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
                true
            }
        }.getOrElse {
            refreshStatus("Unable to prompt Shizuku permission: ${it.localizedMessage ?: "Unknown error"}")
            false
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                appContext.packageManager.getPackageInfo(packageName, 0)
            }
            true
        }.getOrDefault(false)
    }

    companion object {
        const val SHIZUKU_MANAGER_PACKAGE = "moe.shizuku.privileged.api"
        private const val SHIZUKU_PERMISSION_REQUEST_CODE = 6080
    }
}
