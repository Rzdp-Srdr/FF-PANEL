package com.example

import com.example.data.AimAssistConfig
import com.example.data.AimControlState
import com.example.data.BodyPartSelection
import com.example.data.FreeFireEdition
import com.example.data.GameSelectionConfig
import com.example.data.UserSessionState
import com.example.data.VisualConfig
import com.example.shizuku.ShizukuStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PanelModelsTest {

    @Test
    fun aimControlState_defaultsToDisabledNoneAndFiftyPercent() {
        val state = AimControlState()
        assertFalse(state.aimbotEnabled)
        assertEquals(BodyPartSelection.NONE, state.selectedBodyPart)
        assertEquals(50f, state.accuracy)
        assertFalse(state.isHighRiskWarning)
    }

    @Test
    fun aimControlState_highRiskWarningOnlyWhenEnabledAndAccuracy100() {
        val disabledAt100 = AimControlState(aimbotEnabled = false, accuracy = 100f)
        assertFalse(disabledAt100.isHighRiskWarning)

        val enabledAt99 = AimControlState(aimbotEnabled = true, accuracy = 99f)
        assertFalse(enabledAt99.isHighRiskWarning)

        val enabledAt100 = AimControlState(aimbotEnabled = true, accuracy = 100f)
        assertTrue(enabledAt100.isHighRiskWarning)
    }

    @Test
    fun userSessionState_displaysGuestModeUntilDisplayNameSaved() {
        val guest = UserSessionState(rememberMeUnlocked = true, displayName = null, onboardingSkipped = true)
        assertFalse(guest.hasDisplayName)
        assertEquals("Guest Mode", guest.displayNameOrGuest)

        val named = UserSessionState(rememberMeUnlocked = true, displayName = "Raj", onboardingSkipped = false)
        assertTrue(named.hasDisplayName)
        assertEquals("Raj", named.displayNameOrGuest)
    }

    @Test
    fun visualConfig_togglesAreCompletelyIndependent() {
        val initial = VisualConfig(
            espEnabled = false,
            whiteBoxEnabled = false,
            lineEnabled = false,
            healthEnabled = false,
            nicknameEnabled = false,
            distanceEnabled = false
        )
        val healthOnly = initial.copy(healthEnabled = true)
        assertTrue(healthOnly.healthEnabled)
        assertFalse(healthOnly.espEnabled)
        assertFalse(healthOnly.whiteBoxEnabled)
        assertFalse(healthOnly.lineEnabled)
        assertFalse(healthOnly.nicknameEnabled)
        assertFalse(healthOnly.distanceEnabled)
    }

    @Test
    fun shizukuStatus_onlineRequiresConnectedBinderPermissionAndApiVersion() {
        val authorizedButDisconnected = ShizukuStatus(
            isBinderConnected = false,
            isPermissionGranted = true,
            apiVersion = 13
        )
        assertFalse(authorizedButDisconnected.isServiceOnline)

        val connectedWithoutPermission = ShizukuStatus(
            isBinderConnected = true,
            isPermissionGranted = false,
            apiVersion = 13
        )
        assertFalse(connectedWithoutPermission.isServiceOnline)

        val connectedAndAuthorized = ShizukuStatus(
            isBinderConnected = true,
            isPermissionGranted = true,
            apiVersion = 13,
            isPreV11 = false
        )
        assertTrue(connectedAndAuthorized.isServiceOnline)
    }

    @Test
    fun freeFireEdition_matchesExpectedPackages() {
        assertTrue(FreeFireEdition.FREE_FIRE.matchesPackage("com.dts.freefireth"))
        assertTrue(FreeFireEdition.FREE_FIRE_MAX.matchesPackage("com.dts.freefiremax"))
        assertTrue(FreeFireEdition.FREE_FIRE_INDIA.matchesPackage("com.dts.freefireind"))
        assertTrue(FreeFireEdition.FREE_FIRE_INDIA.matchesPackage("com.garena.game.ffi"))
        assertFalse(FreeFireEdition.FREE_FIRE.matchesPackage("com.dts.freefiremax"))

        val remembered = GameSelectionConfig(
            rememberMyChoice = true,
            selectedEdition = FreeFireEdition.FREE_FIRE_MAX
        )
        assertTrue(remembered.rememberMyChoice)
        assertEquals(FreeFireEdition.FREE_FIRE_MAX, remembered.selectedEdition)

        val assistDefaults = AimAssistConfig()
        assertFalse(assistDefaults.assistEnabled)
    }
}
