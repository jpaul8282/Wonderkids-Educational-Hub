package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hashes and verifies Parent Gate PINs using PBKDF2-HMAC-SHA256 with a random salt
 * and constant-time comparison. Works across Android API 24+ and JVM unit tests.
 */
object PinHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val FORMAT_PREFIX = "pbkdf2_sha256"
    private const val DEFAULT_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private val HEX_CHARS = "0123456789abcdef".toCharArray()
    private val secureRandom = SecureRandom()

    fun isValidPinFormat(pin: String): Boolean =
        pin.length == 4 && pin.all { it in '0'..'9' }

    fun isHashed(storedValue: String): Boolean {
        val parts = storedValue.split('$')
        return parts.size == 4 && parts[0] == FORMAT_PREFIX
    }

    fun hashPin(
        pin: String,
        iterations: Int = DEFAULT_ITERATIONS,
        salt: ByteArray = generateSalt()
    ): String {
        val derived = deriveKey(pin.toCharArray(), salt, iterations)
        return "$FORMAT_PREFIX$$iterations$${bytesToHex(salt)}$${bytesToHex(derived)}"
    }

    fun verifyPin(candidatePin: String, storedValue: String): Boolean {
        if (storedValue.isEmpty() || candidatePin.isEmpty()) return false
        return if (isHashed(storedValue)) {
            verifyHashedPin(candidatePin, storedValue)
        } else {
            // Backward compatibility for legacy pre-migration plaintext PINs
            MessageDigest.isEqual(
                candidatePin.toByteArray(Charsets.UTF_8),
                storedValue.toByteArray(Charsets.UTF_8)
            )
        }
    }

    private fun verifyHashedPin(candidatePin: String, storedHash: String): Boolean {
        val parts = storedHash.split('$')
        if (parts.size != 4 || parts[0] != FORMAT_PREFIX) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations <= 0) return false
        val salt = hexToBytes(parts[2]) ?: return false
        val expected = hexToBytes(parts[3]) ?: return false
        val actual = deriveKey(candidatePin.toCharArray(), salt, iterations)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(chars, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    private fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val out = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            out[i * 2] = HEX_CHARS[v ushr 4]
            out[i * 2 + 1] = HEX_CHARS[v and 0x0F]
        }
        return String(out)
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0 || hex.isEmpty()) return null
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = hex[i * 2].digitToIntOrNull(16) ?: return null
            val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
