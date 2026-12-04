package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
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
    private val overlayLifecycleFlow = MutableStateFlow(OverlayLifecycleState())

    private object Keys {
        val LEGACY_REMEMBER_ME_UNLOCKED = booleanPreferencesKey("remember_me_unlocked")
        val REMEMBER_ME_UNLOCKED = booleanPreferencesKey("remember_me_session_v2")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val NAME_SKIPPED = booleanPreferencesKey("name_skipped")
        val CUSTOM_PASSCODE_HASH = stringPreferencesKey("custom_passcode_hash")
        val GAME_SELECTION_JSON = stringPreferencesKey("game_selection_json")
        val VISUAL_CONFIG_JSON = stringPreferencesKey("visual_config_json")
        val AIM_CONTROL_JSON = stringPreferencesKey("aim_control_json")
        val AIM_ASSIST_JSON = stringPreferencesKey("aim_assist_json")
        val STREAMER_MODE = booleanPreferencesKey("streamer_mode")
        val OVERLAY_ALPHA = floatPreferencesKey("overlay_alpha")
        val OVERLAY_SCALE = floatPreferencesKey("overlay_scale")
        val OVERLAY_POS_X = intPreferencesKey("overlay_pos_x")
        val OVERLAY_POS_Y = intPreferencesKey("overlay_pos_y")
        val THEME_CONFIG_JSON = stringPreferencesKey("theme_config_json")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val BATTERY_FRIENDLY = booleanPreferencesKey("battery_friendly")
    }

    val state: StateFlow<PanelSettingsState> = combine(
        appContext.panelDataStore.data,
        overlayRunningFlow,
        overlayLifecycleFlow
    ) { prefs, isOverlayRunning, lifecycle ->
        val gameSelection = prefs[Keys.GAME_SELECTION_JSON]?.let { raw ->
            runCatching { json.decodeFromString<GameSelectionConfig>(raw) }.getOrNull()
        } ?: GameSelectionConfig()

        val visualConfig = prefs[Keys.VISUAL_CONFIG_JSON]?.let { raw ->
            runCatching { json.decodeFromString<VisualConfig>(raw) }.getOrNull()
        } ?: VisualConfig()

        val aimControl = prefs[Keys.AIM_CONTROL_JSON]?.let { raw ->
            runCatching { json.decodeFromString<AimControlState>(raw) }.getOrNull()
        } ?: AimControlState()

        val aimAssist = prefs[Keys.AIM_ASSIST_JSON]?.let { raw ->
            runCatching { json.decodeFromString<AimAssistConfig>(raw) }.getOrNull()
        } ?: AimAssistConfig()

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
            gameSelection = gameSelection,
            visualConfig = visualConfig,
            aimControl = aimControl,
            aimAssist = aimAssist,
            streamerMode = prefs[Keys.STREAMER_MODE] ?: false,
            overlayAppearance = OverlayAppearanceConfig(
                alpha = (prefs[Keys.OVERLAY_ALPHA] ?: 0.94f).coerceIn(0.40f, 1.0f),
                scale = (prefs[Keys.OVERLAY_SCALE] ?: 1.0f).coerceIn(0.75f, 1.25f),
                posX = (prefs[Keys.OVERLAY_POS_X] ?: 36).coerceAtLeast(0),
                posY = (prefs[Keys.OVERLAY_POS_Y] ?: 36).coerceAtLeast(0)
            ),
            themeConfig = themeConfig,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            batteryFriendlyMode = prefs[Keys.BATTERY_FRIENDLY] ?: false,
            overlayRunning = isOverlayRunning,
            overlayLifecycle = lifecycle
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

    fun updateOverlayLifecycle(lifecycle: OverlayLifecycleState) {
        overlayLifecycleFlow.value = lifecycle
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

    suspend fun updateGameSelection(transform: (GameSelectionConfig) -> GameSelectionConfig) {
        val updated = transform(state.value.gameSelection)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.GAME_SELECTION_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun updateVisualConfig(transform: (VisualConfig) -> VisualConfig) {
        val updated = transform(state.value.visualConfig)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.VISUAL_CONFIG_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun updateAimControl(transform: (AimControlState) -> AimControlState) {
        val updated = transform(state.value.aimControl)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.AIM_CONTROL_JSON] = json.encodeToString(updated)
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

    suspend fun updateAimAssist(transform: (AimAssistConfig) -> AimAssistConfig) {
        val updated = transform(state.value.aimAssist)
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.AIM_ASSIST_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setStreamerMode(enabled: Boolean) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.STREAMER_MODE] = enabled
        }
    }

    suspend fun updateOverlayAppearance(alpha: Float? = null, scale: Float? = null) {
        appContext.panelDataStore.edit { prefs ->
            alpha?.let { prefs[Keys.OVERLAY_ALPHA] = it.coerceIn(0.40f, 1.0f) }
            scale?.let { prefs[Keys.OVERLAY_SCALE] = it.coerceIn(0.75f, 1.25f) }
        }
    }

    suspend fun updateOverlayPosition(posX: Int, posY: Int) {
        appContext.panelDataStore.edit { prefs ->
            prefs[Keys.OVERLAY_POS_X] = posX.coerceAtLeast(0)
            prefs[Keys.OVERLAY_POS_Y] = posY.coerceAtLeast(0)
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
