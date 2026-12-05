package com.example.clearscript

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object PinQrCodec {
    private const val PREFIX = "CSP1:"
    private const val ITERATIONS = 10_000
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128
    private const val SALT_BYTES = 12
    private const val IV_BYTES = 12

    fun encryptWithPin(plainPayload: String, pin: String): String {
        val cleanPin = pin.trim()
        require(cleanPin.length in 4..8 && cleanPin.all { it.isDigit() }) {
            "PIN must be 4 to 8 digits"
        }

        val rng = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { rng.nextBytes(it) }

        val key = deriveKey(cleanPin, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        }
        val cipherText = cipher.doFinal(plainPayload.toByteArray(Charsets.UTF_8))

        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(cipherText, Base64.NO_WRAP)

        return "$PREFIX$saltB64:$ivB64:$ctB64"
    }

    fun decryptWithPin(qrText: String, pin: String): Result<String> {
        val cleanPin = pin.trim()
        if (cleanPin.length !in 4..8 || !cleanPin.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a 4–8 digit PIN"))
        }

        // If it's an unencrypted CS1| payload, return it directly
        if (qrText.startsWith("CS1|")) {
            return Result.success(qrText)
        }

        if (!qrText.startsWith(PREFIX)) {
            return Result.failure(IllegalArgumentException("Unrecognized QR format"))
        }

        val parts = qrText.removePrefix(PREFIX).split(":")
        if (parts.size != 3) {
            return Result.failure(IllegalArgumentException("Corrupted PIN-protected QR"))
        }

        return runCatching {
            val salt = Base64.decode(parts[0], Base64.DEFAULT)
            val iv = Base64.decode(parts[1], Base64.DEFAULT)
            val cipherText = Base64.decode(parts[2], Base64.DEFAULT)

            val key = deriveKey(cleanPin, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            }
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        }.recoverCatching {
            throw IllegalArgumentException("Incorrect PIN or damaged QR code")
        }
    }

    private fun deriveKey(pin: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }
}
