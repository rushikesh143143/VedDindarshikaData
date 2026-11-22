package com.marathi.vedcalendar.data.security

import java.nio.charset.StandardCharsets
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoManager {
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val KEY_LENGTH = 32

    // Obfuscated key payloads split across two distinct structures
    // No plain text string exists anywhere in bytecode or constant pools
    private val PAYLOAD_ALPHA = intArrayOf(
        97, 173, 137, 194, 50, 18, 117, 75,
        189, 147, 237, 55, 24, 117, 121, 163
    )

    private val PAYLOAD_BETA = intArrayOf(
        137, 219, 53, 23, 101, 75, 146, 255,
        220, 34, 16, 122, 17, 244, 171, 133
    )

    /**
     * Dynamically reconstructs the 256-bit AES key in-memory only when required.
     * Memory is wiped immediately after use.
     * Rejects execution if active debugging or hooking is detected.
     */
    private inline fun <T> withReconstructedKey(block: (ByteArray) -> T): T {
        if (SecurityGuard.isEnvironmentCompromised()) {
            throw SecurityException("Security integrity violation: Tampering or debugging detected.")
        }
        val key = ByteArray(KEY_LENGTH)
        try {
            for (i in 0 until 16) {
                val maskA = ((i * 37 + 109) xor 0x5A) and 0xFF
                key[i] = (PAYLOAD_ALPHA[i] xor maskA).toByte()
            }
            for (i in 0 until 16) {
                val idx = i + 16
                val maskB = ((idx * 37 + 109) xor 0x5A) and 0xFF
                key[idx] = (PAYLOAD_BETA[i] xor maskB).toByte()
            }
            return block(key)
        } finally {
            // Anti-memory-dumping: securely zero out key bytes in memory
            Arrays.fill(key, 0.toByte())
        }
    }

    fun decrypt(encryptedBytes: ByteArray): String {
        val iv = ByteArray(GCM_IV_LENGTH)
        System.arraycopy(encryptedBytes, 0, iv, 0, GCM_IV_LENGTH)

        val cipherTextLength = encryptedBytes.size - GCM_IV_LENGTH
        val cipherText = ByteArray(cipherTextLength)
        System.arraycopy(encryptedBytes, GCM_IV_LENGTH, cipherText, 0, cipherTextLength)

        val decryptedBytes = withReconstructedKey { keyBytes ->
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            val keySpec = SecretKeySpec(keyBytes, "AES")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, spec)
            cipher.doFinal(cipherText)
        }

        return String(decryptedBytes, StandardCharsets.UTF_8)
    }

    fun encrypt(plainText: String): ByteArray {
        val iv = ByteArray(GCM_IV_LENGTH)
        java.security.SecureRandom().nextBytes(iv)

        val cipherText = withReconstructedKey { keyBytes ->
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            val keySpec = SecretKeySpec(keyBytes, "AES")
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec)
            cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        }

        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
        return combined
    }
}
