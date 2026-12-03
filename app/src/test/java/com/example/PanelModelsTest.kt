package com.example

import com.example.data.AimControlState
import com.example.data.BodyPartSelection
import com.example.data.UserSessionState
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
}
