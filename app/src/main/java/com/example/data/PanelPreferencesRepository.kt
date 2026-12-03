package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json

private val Context.panelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ff_panel_preferences"
)

class PanelPreferencesRepository(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val overlayRunningFlow = MutableStateFlow(false)

    private object Keys {
        val LEGACY_REMEMBER_ME_UNLOCKED = booleanPreferencesKey("remember_me_unlocked")
        val REMEMBER_ME_UNLOCKED = booleanPreferencesKey("remember_me_session_v2")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val NAME_SKIPPED = booleanPreferencesKey("name_skipped")
        val CUSTOM_PASSCODE_HASH = stringPreferencesKey("custom_passcode_hash")
        val VISUAL_CONFIG_JSON = stringPreferencesKey("visual_config_json")
        val AIM_CONTROL_JSON = stringPreferencesKey("aim_control_json")
        val STREAMER_MODE = booleanPreferencesKey("streamer_mode")
        val OVERLAY_ALPHA = floatPreferencesKey("overlay_alpha")
        val OVERLAY_SCALE = floatPreferencesKey("overlay_scale")
        val THEME_CONFIG_JSON = stringPreferencesKey("theme_config_json")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val BATTERY_FRIENDLY = booleanPreferencesKey("battery_friendly")
    }

    val state: StateFlow<PanelSettingsState> = combine(
        appContext.panelDataStore.data,
        overlayRunningFlow
    ) { prefs, isOverlayRunning ->
        val visualConfig = prefs[Keys.VISUAL_CONFIG_JSON]?.let { raw ->
            runCatching { json.decodeFromString<VisualConfig>(raw) }.getOrNull()
        } ?: VisualConfig()

        val aimControl = prefs[Keys.AIM_CONTROL_JSON]?.let { raw ->
            runCatching { json.decodeFromString<AimControlState>(raw) }.getOrNull()
        } ?: AimControlState()

        val themeConfig = prefs[Keys.THEME_CONFIG_JSON]?.let { raw ->
            runCatching { json.decodeFromString<ThemeConfig>(raw) }.getOrNull()
        } ?: ThemeConfig()

        val userSession = UserSessionState(
            rememberMeUnlocked = prefs[Keys.REMEMBER_ME_UNLOCKED] ?: false,
            displayName = prefs[Keys.DISPLAY_NAME],
            onboardingSkipped = prefs[Keys.NAME_SKIPPED] ?: false
        )

        PanelSettingsState(
            isLoaded = true,
            userSession = userSession,
            customPasscodeHash = prefs[Keys.CUSTOM_PASSCODE_HASH],
            visualConfig = visualConfig,
            aimControl = aimControl,
            streamerMode = prefs[Keys.STREAMER_MODE] ?: false,
            overlayAppearance = OverlayAppearanceConfig(
                alpha = (prefs[Keys.OVERLAY_ALPHA] ?: 0.92f).coerceIn(0.35f, 1.0f),
                scale = (prefs[Keys.OVERLAY_SCALE] ?: 1.0f).coerceIn(0.80f, 1.25f)
            ),
            themeConfig = themeConfig,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            batteryFriendlyMode = prefs[Keys.BATTERY_FRIENDLY] ?: false,
            overlayRunning = isOverlayRunning
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = PanelSettingsState()
    )

    val isPreferencesLoaded: StateFlow<Boolean> = state
        .combine(overlayRunningFlow) { settings, _ -> settings.isLoaded }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = state.value.isLoaded
        )

    fun setOverlayRunning(running: Boolean) {
        overlayRunningFlow.value = running
    }

    suspend fun setRememberMeUnlocked(unlocked: Boolean) {
        appContext.panelDataStore.edit { prefs ->
            prefs.remove(Keys.LEGACY_REMEMBER_ME_UNLOCKED)
            prefs[Keys.REMEMBER_ME_UNLOCKED] = unlocked
        }
    }

    suspend fun saveDisplayName(displayName: String) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim()
            prefs[Keys.NAME_SKIPPED] = false
        }
    }

    suspend fun markNameSkipped() {
        appContext.panelDataStore.edit { prefs ->
            prefs.remove(Keys.DISPLAY_NAME)
            prefs[Keys.NAME_SKIPPED] = true
        }
    }

    suspend fun signOutSession() {
        appContext.panelDataStore.edit { prefs ->
            prefs.remove(Keys.LEGACY_REMEMBER_ME_UNLOCKED)
            prefs[Keys.REMEMBER_ME_UNLOCKED] = false
            prefs.remove(Keys.DISPLAY_NAME)
            prefs[Keys.NAME_SKIPPED] = false
        }
    }

    suspend fun saveCustomPasscodeHash(digestHex: String) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PASSCODE_HASH] = digestHex
        }
    }

    suspend fun resetCustomPasscodeHash() {
        appContext.panelDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_PASSCODE_HASH)
        }
    }

    suspend fun updateVisualConfig(transform: (VisualConfig) -> VisualConfig) {
        val updated = transform(state.value.visualConfig)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.VISUAL_CONFIG_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setAimbotEnabled(enabled: Boolean) {
        val current = state.value.aimControl
        val updated = if (enabled) {
            current.copy(
                aimbotEnabled = true,
                selectedBodyPart = BodyPartSelection.NONE
            )
        } else {
            current.copy(
                aimbotEnabled = false,
                selectedBodyPart = BodyPartSelection.NONE
            )
        }
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.AIM_CONTROL_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun selectBodyPart(bodyPart: BodyPartSelection) {
        val current = state.value.aimControl
        if (!current.aimbotEnabled) return
        val updated = current.copy(selectedBodyPart = bodyPart)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.AIM_CONTROL_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setAccuracy(accuracy: Float) {
        val current = state.value.aimControl
        if (!current.aimbotEnabled) return
        val updated = current.copy(accuracy = accuracy.coerceIn(0f, 100f))
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.AIM_CONTROL_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setStreamerMode(enabled: Boolean) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.STREAMER_MODE] = enabled
        }
    }

    suspend fun updateOverlayAppearance(alpha: Float? = null, scale: Float? = null) {
        appContext.panelDataStore.edit { prefs ->
            alpha?.let { prefs[Keys.OVERLAY_ALPHA] = it.coerceIn(0.35f, 1.0f) }
            scale?.let { prefs[Keys.OVERLAY_SCALE] = it.coerceIn(0.80f, 1.25f) }
        }
    }

    suspend fun updateThemeConfig(transform: (ThemeConfig) -> ThemeConfig) {
        val updated = transform(state.value.themeConfig)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.THEME_CONFIG_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.ANIMATIONS_ENABLED] = enabled
        }
    }

    suspend fun setBatteryFriendlyMode(enabled: Boolean) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.BATTERY_FRIENDLY] = enabled
        }
    }

    suspend fun resetAllSettings() {
        appContext.panelDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
