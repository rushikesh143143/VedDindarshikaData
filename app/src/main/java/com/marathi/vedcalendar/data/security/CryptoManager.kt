package com.marathi.vedcalendar.data.security

import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoManager {
    // 256-bit AES Key (32 bytes)
    // Protected key constant for authentic data verification
    private const val KEY_PHRASE = "VedDindarshikaPanchangSecret2027"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128

    fun decrypt(encryptedBytes: ByteArray): String {
        val key = KEY_PHRASE.toByteArray(StandardCharsets.UTF_8)
        val iv = ByteArray(GCM_IV_LENGTH)
        System.arraycopy(encryptedBytes, 0, iv, 0, GCM_IV_LENGTH)

        val cipherTextLength = encryptedBytes.size - GCM_IV_LENGTH
        val cipherText = ByteArray(cipherTextLength)
        System.arraycopy(encryptedBytes, GCM_IV_LENGTH, cipherText, 0, cipherTextLength)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        val keySpec = SecretKeySpec(key, "AES")
        cipher.init(Cipher.DECRYPT_MODE, keySpec, spec)

        val decryptedBytes = cipher.doFinal(cipherText)
        return String(decryptedBytes, StandardCharsets.UTF_8)
    }

    fun encrypt(plainText: String): ByteArray {
        val key = KEY_PHRASE.toByteArray(StandardCharsets.UTF_8)
        val iv = ByteArray(GCM_IV_LENGTH)
        java.security.SecureRandom().nextBytes(iv)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        val keySpec = SecretKeySpec(key, "AES")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec)

        val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
        return combined
    }
}
