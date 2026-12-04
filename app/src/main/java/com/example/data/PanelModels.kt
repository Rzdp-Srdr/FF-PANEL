package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class FreeFireEdition(
    val displayName: String,
    val primaryPackage: String,
    val alternatePackage: String? = null
) {
    FREE_FIRE(
        displayName = "FREE FIRE",
        primaryPackage = "com.dts.freefireth"
    ),
    FREE_FIRE_MAX(
        displayName = "FREE FIRE MAX",
        primaryPackage = "com.dts.freefiremax"
    ),
    FREE_FIRE_INDIA(
        displayName = "FREE FIRE INDIA",
        primaryPackage = "com.dts.freefireind",
        alternatePackage = "com.garena.game.ffi"
    );

    fun matchesPackage(pkg: String?): Boolean {
        if (pkg.isNullOrBlank()) return false
        return pkg == primaryPackage || (alternatePackage != null && pkg == alternatePackage)
    }
}

@Serializable
data class GameSelectionConfig(
    val rememberMyChoice: Boolean = false,
    val selectedEdition: FreeFireEdition? = null
)

@Serializable
data class VisualConfig(
    val espEnabled: Boolean = true,
    val whiteBoxEnabled: Boolean = false,
    val lineEnabled: Boolean = false,
    val healthEnabled: Boolean = true,
    val nicknameEnabled: Boolean = true,
    val distanceEnabled: Boolean = true
)

@Serializable
enum class BodyPartSelection(val label: String) {
    NONE("None"),
    HEAD("HEAD"),
    NECK("NECK"),
    BODY("BODY")
}

@Serializable
data class AimControlState(
    val aimbotEnabled: Boolean = false,
    val selectedBodyPart: BodyPartSelection = BodyPartSelection.NONE,
    val accuracy: Float = 50f,
    val smoothTargetLock: Boolean = false,
    val fovCirclePreview: Boolean = false,
    val recoilControlPreview: Boolean = false
) {
    val isHighRiskWarning: Boolean
        get() = aimbotEnabled && accuracy.toInt() >= 100
}

@Serializable
data class AimAssistConfig(
    val assistEnabled: Boolean = false,
    val crosshairSnapPreview: Boolean = false,
    val dragSensitivityBoost: Boolean = false,
    val touchResponseSmoothing: Boolean = false
)

@Serializable
data class UserSessionState(
    val rememberMeUnlocked: Boolean = false,
    val displayName: String? = null,
    val onboardingSkipped: Boolean = false
) {
    val hasDisplayName: Boolean
        get() = !displayName.isNullOrBlank()

    val displayNameOrGuest: String
        get() = displayName?.takeIf { it.isNotBlank() } ?: "Guest Mode"
}

@Serializable
data class OverlayAppearanceConfig(
    val alpha: Float = 0.94f,
    val scale: Float = 1.0f,
    val posX: Int = 36,
    val posY: Int = 36
)

data class OverlayLifecycleState(
    val isSessionArmed: Boolean = false,
    val armedEdition: FreeFireEdition? = null,
    val armedPackageName: String? = null,
    val isGameInForeground: Boolean = false,
    val isOverlayVisible: Boolean = false,
    val hasUsageAccess: Boolean = false,
    val statusNote: String = "Panel standby"
)

@Serializable
enum class ThemePreset(
    val displayName: String,
    val primaryHex: Long,
    val accentHex: Long
) {
    CRIMSON_NEON("Crimson Neon", 0xFFFF1E38, 0xFFFF4D62),
    BLOOD_EMBER("Blood Ember", 0xFFFF3D1E, 0xFFFF7043),
    CYBER_RUBY("Cyber Ruby", 0xFFE11D48, 0xFFFB7185)
}

@Serializable
enum class SurfaceContrast(val displayName: String) {
    OBSIDIAN("Obsidian Black"),
    CARBON("Carbon Slate")
}

@Serializable
data class ThemeConfig(
    val preset: ThemePreset = ThemePreset.CRIMSON_NEON,
    val contrast: SurfaceContrast = SurfaceContrast.OBSIDIAN,
    val gridIntensity: Float = 0.65f
)

data class PanelSettingsState(
    val isLoaded: Boolean = false,
    val userSession: UserSessionState = UserSessionState(),
    val customPasscodeHash: String? = null,
    val gameSelection: GameSelectionConfig = GameSelectionConfig(),
    val visualConfig: VisualConfig = VisualConfig(),
    val aimControl: AimControlState = AimControlState(),
    val aimAssist: AimAssistConfig = AimAssistConfig(),
    val streamerMode: Boolean = false,
    val overlayAppearance: OverlayAppearanceConfig = OverlayAppearanceConfig(),
    val themeConfig: ThemeConfig = ThemeConfig(),
    val animationsEnabled: Boolean = true,
    val batteryFriendlyMode: Boolean = false,
    val overlayRunning: Boolean = false,
    val overlayLifecycle: OverlayLifecycleState = OverlayLifecycleState()
)
