package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PanelSettingsState
import com.example.di.PanelAppGraph
import com.example.security.AuthValidationResult
import com.example.security.PinAuthenticator
import com.example.service.OverlayService
import com.example.shizuku.ShizukuStatus
import com.example.util.AppLauncherHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Screen2Phase {
    data object Auth : Screen2Phase
    data object PermissionCheck : Screen2Phase
    data object Initializing : Screen2Phase
    data object NameSetup : Screen2Phase
    data object Dashboard : Screen2Phase
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PanelAppGraph.getRepository(application)
    private val shizukuManager = PanelAppGraph.getShizukuManager(application)

    val settingsState: StateFlow<PanelSettingsState> = repository.state
    val isPreferencesLoaded: StateFlow<Boolean> = repository.isPreferencesLoaded
    val shizukuStatus: StateFlow<ShizukuStatus> = shizukuManager.status

    private val _screen2Phase = MutableStateFlow<Screen2Phase>(Screen2Phase.Auth)
    val screen2Phase: StateFlow<Screen2Phase> = _screen2Phase.asStateFlow()

    private val _passwordInput = MutableStateFlow("")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _rememberMeChecked = MutableStateFlow(false)
    val rememberMeChecked: StateFlow<Boolean> = _rememberMeChecked.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _displayNameInput = MutableStateFlow("")
    val displayNameInput: StateFlow<String> = _displayNameInput.asStateFlow()

    private val _displayNameError = MutableStateFlow<String?>(null)
    val displayNameError: StateFlow<String?> = _displayNameError.asStateFlow()

    private val _hasOverlayPermission = MutableStateFlow(
        AppLauncherHelper.hasOverlayPermission(application)
    )
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _permissionFeedback = MutableStateFlow<String?>(null)
    val permissionFeedback: StateFlow<String?> = _permissionFeedback.asStateFlow()

    private val _initStepIndex = MutableStateFlow(0)
    val initStepIndex: StateFlow<Int> = _initStepIndex.asStateFlow()

    private var initJob: Job? = null

    val initMessages: List<String> = listOf(
        "Checking overlay permission...",
        "Checking Shizuku status...",
        "Preparing interface...",
        "Welcome to FF Panel..."
    )

    fun onEnterScreen2(context: Context) {
        val currentState = settingsState.value
        if (!currentState.isLoaded) return
        val currentSession = currentState.userSession
        if (currentSession.rememberMeUnlocked && _screen2Phase.value == Screen2Phase.Auth) {
            evaluateOverlayPermissionAndAdvance(context, showFeedbackIfDenied = false)
        }
    }

    fun onPasswordChanged(value: String) {
        _passwordInput.value = value
        if (_authError.value != null) {
            _authError.value = null
        }
    }

    fun onRememberMeChanged(checked: Boolean) {
        _rememberMeChecked.value = checked
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun submitLogin(context: Context) {
        when (PinAuthenticator.verify(_passwordInput.value, settingsState.value.customPasscodeHash)) {
            AuthValidationResult.Empty -> {
                _authError.value = "Please enter your key."
            }
            AuthValidationResult.Invalid -> {
                _authError.value = "Incorrect Key. Try Again."
            }
            AuthValidationResult.Success -> {
                _authError.value = null
                _passwordInput.value = ""
                val remember = _rememberMeChecked.value
                viewModelScope.launch {
                    repository.setRememberMeUnlocked(remember)
                }
                evaluateOverlayPermissionAndAdvance(context, showFeedbackIfDenied = false)
            }
        }
    }

    fun updatePasscode(newPasscode: String, confirmPasscode: String): String? {
        val candidate = newPasscode.trim()
        val confirm = confirmPasscode.trim()
        if (!PinAuthenticator.isValidFourDigitPasscode(candidate)) {
            return "Passcode must be a 4-digit numeric code."
        }
        if (candidate != confirm) {
            return "Passcodes do not match."
        }
        val hash = PinAuthenticator.hashPasscode(candidate)
        viewModelScope.launch {
            repository.saveCustomPasscodeHash(hash)
        }
        return null
    }

    fun resetPasscodeToDefault() {
        viewModelScope.launch {
            repository.resetCustomPasscodeHash()
        }
    }

    fun onDisplayNameChanged(value: String) {
        _displayNameInput.value = value.take(24)
        if (_displayNameError.value != null) {
            _displayNameError.value = null
        }
    }

    fun submitDisplayName(): Boolean {
        val candidate = _displayNameInput.value.trim()
        if (candidate.isEmpty()) {
            _displayNameError.value = "Please enter what we should call you, or tap Skip."
            return false
        }
        _displayNameError.value = null
        viewModelScope.launch {
            repository.saveDisplayName(candidate)
        }
        _screen2Phase.value = Screen2Phase.Dashboard
        return true
    }

    fun updateDisplayNameFromProfile(newName: String): String? {
        val candidate = newName.trim()
        if (candidate.isEmpty()) {
            return "Please enter a valid name."
        }
        viewModelScope.launch {
            repository.saveDisplayName(candidate)
        }
        return null
    }

    fun skipDisplayNameSetup() {
        _displayNameError.value = null
        viewModelScope.launch {
            repository.markNameSkipped()
        }
        _screen2Phase.value = Screen2Phase.Dashboard
    }

    fun signOut(context: Context) {
        initJob?.cancel()
        stopOverlay(context)
        viewModelScope.launch {
            repository.signOutSession()
        }
        _passwordInput.value = ""
        _displayNameInput.value = ""
        _authError.value = null
        _displayNameError.value = null
        _rememberMeChecked.value = false
        _screen2Phase.value = Screen2Phase.Auth
    }

    fun refreshPermissions(context: Context) {
        val granted = AppLauncherHelper.hasOverlayPermission(context)
        _hasOverlayPermission.value = granted
        if (_screen2Phase.value is Screen2Phase.PermissionCheck && granted) {
            _permissionFeedback.value = null
            beginInitialization()
        }
    }

    fun evaluateOverlayPermissionAndAdvance(
        context: Context,
        showFeedbackIfDenied: Boolean = true
    ) {
        val granted = AppLauncherHelper.hasOverlayPermission(context)
        _hasOverlayPermission.value = granted
        if (granted) {
            _permissionFeedback.value = null
            beginInitialization()
        } else {
            _screen2Phase.value = Screen2Phase.PermissionCheck
            if (showFeedbackIfDenied) {
                _permissionFeedback.value =
                    "Overlay permission is still disabled. Enable it in Android Settings first."
            }
        }
    }

    private fun beginInitialization() {
        initJob?.cancel()
        _screen2Phase.value = Screen2Phase.Initializing
        _initStepIndex.value = 0

        initJob = viewModelScope.launch {
            val stepDelay = if (settingsState.value.animationsEnabled) 520L else 180L
            for (index in initMessages.indices) {
                _initStepIndex.value = index
                if (index == 1) {
                    shizukuManager.refreshStatus()
                }
                delay(stepDelay)
            }
            val session = settingsState.value.userSession
            _screen2Phase.value = if (session.rememberMeUnlocked && (session.hasDisplayName || session.onboardingSkipped)) {
                Screen2Phase.Dashboard
            } else {
                _displayNameInput.value = session.displayName.orEmpty()
                Screen2Phase.NameSetup
            }
        }
    }

    fun startOverlay(context: Context): Boolean {
        if (!AppLauncherHelper.hasOverlayPermission(context)) {
            _hasOverlayPermission.value = false
            return false
        }
        val intent = Intent(context, OverlayService::class.java).apply {
            action = OverlayService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
        return true
    }

    fun stopOverlay(context: Context) {
        val intent = Intent(context, OverlayService::class.java).apply {
            action = OverlayService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun openOverlayExpanded(context: Context): Boolean {
        if (!AppLauncherHelper.hasOverlayPermission(context)) {
            _hasOverlayPermission.value = false
            return false
        }
        val intent = Intent(context, OverlayService::class.java).apply {
            action = OverlayService.ACTION_EXPAND
        }
        ContextCompat.startForegroundService(context, intent)
        return true
    }

    fun setStreamerMode(enabled: Boolean) {
        viewModelScope.launch { repository.setStreamerMode(enabled) }
    }

    fun updateOverlayAppearance(alpha: Float? = null, scale: Float? = null) {
        viewModelScope.launch { repository.updateOverlayAppearance(alpha, scale) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAnimationsEnabled(enabled) }
    }

    fun setBatteryFriendlyMode(enabled: Boolean) {
        viewModelScope.launch { repository.setBatteryFriendlyMode(enabled) }
    }

    fun resetAllSettings() {
        viewModelScope.launch { repository.resetAllSettings() }
    }

    fun refreshShizuku() {
        shizukuManager.refreshStatus()
    }

    fun requestShizukuPermission(): Boolean {
        return shizukuManager.requestPermission()
    }
}
