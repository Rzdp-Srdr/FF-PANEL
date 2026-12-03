package com.example

import com.example.security.AuthValidationResult
import com.example.security.PinAuthenticator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinAuthenticatorTest {

    @Test
    fun verify_returnsEmpty_whenInputBlank() {
        assertEquals(AuthValidationResult.Empty, PinAuthenticator.verify(""))
        assertEquals(AuthValidationResult.Empty, PinAuthenticator.verify("   "))
    }

    @Test
    fun verify_returnsInvalid_whenPasscodeWrong() {
        assertEquals(AuthValidationResult.Invalid, PinAuthenticator.verify("1234"))
        assertEquals(AuthValidationResult.Invalid, PinAuthenticator.verify("0609"))
    }

    @Test
    fun verify_returnsSuccess_whenPasscodeValid() {
        assertEquals(AuthValidationResult.Success, PinAuthenticator.verify("0608"))
    }

    @Test
    fun isValidFourDigitPasscode_requiresExactlyFourDigits() {
        assertTrue(PinAuthenticator.isValidFourDigitPasscode("1234"))
        assertTrue(PinAuthenticator.isValidFourDigitPasscode("0608"))
        assertFalse(PinAuthenticator.isValidFourDigitPasscode("123"))
        assertFalse(PinAuthenticator.isValidFourDigitPasscode("12345"))
        assertFalse(PinAuthenticator.isValidFourDigitPasscode("12ab"))
    }

    @Test
    fun verify_usesCustomHash_whenSet() {
        val customHash = PinAuthenticator.hashPasscode("4321")
        assertEquals(AuthValidationResult.Success, PinAuthenticator.verify("4321", customHash))
        assertEquals(AuthValidationResult.Invalid, PinAuthenticator.verify("0608", customHash))
    }
}
