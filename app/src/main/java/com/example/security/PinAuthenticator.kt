package com.example.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

sealed interface AuthValidationResult {
    data object Success : AuthValidationResult
    data object Empty : AuthValidationResult
    data object Invalid : AuthValidationResult
}

object PinAuthenticator {
    private const val SALT = "RX_FFPANEL_2026_SALT"
    private const val EXPECTED_DIGEST_HEX =
        "84b7111b3258bb1e7f67a44c11babbbd021f37eceae9a55974c87085aa4c8b7d"
    private val FOUR_DIGIT_REGEX = Regex("^[0-9]{4}$")

    fun verify(input: String, customDigestHex: String? = null): AuthValidationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return AuthValidationResult.Empty

        val expectedHex = customDigestHex?.takeIf { it.length == 64 } ?: EXPECTED_DIGEST_HEX
        val candidateBytes = sha256("$SALT:$trimmed")
        val expectedBytes = hexToBytes(expectedHex)
        return if (MessageDigest.isEqual(candidateBytes, expectedBytes)) {
            AuthValidationResult.Success
        } else {
            AuthValidationResult.Invalid
        }
    }

    fun isValidFourDigitPasscode(passcode: String): Boolean {
        return FOUR_DIGIT_REGEX.matches(passcode)
    }

    fun hashPasscode(passcode: String): String {
        require(isValidFourDigitPasscode(passcode)) {
            "Passcode must be a 4-digit numeric code."
        }
        return sha256("$SALT:$passcode").joinToString(separator = "") { byte ->
            "%02x".format(byte)
        }
    }

    private fun sha256(value: String): ByteArray {
        return MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.UTF_8))
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val output = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            output[i / 2] = ((Character.digit(hex[i], 16) shl 4) +
                Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return output
    }
}
