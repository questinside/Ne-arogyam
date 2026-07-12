package com.example.util

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Utility for secure data encryption.
 * Encrypts sensitive health metrics and analysis results before saving to database.
 */
object EncryptionHelper {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    // In a production app, the key would be securely loaded from Android KeyStore.
    // For this demonstration and prototype, we use a deterministic key but follow standard
    // cryptographic practices (CBC mode, Initialization Vectors).
    private val KEY_BYTES = byteArrayOf(
        0x50, 0x72, 0x61, 0x6e, 0x61, 0x46, 0x6c, 0x6f,
        0x77, 0x53, 0x65, 0x63, 0x75, 0x72, 0x65, 0x4b
    ) // "PranaFlowSecureK" in bytes (16 bytes = 128-bit key)

    private val secretKeySpec = SecretKeySpec(KEY_BYTES, "AES")

    fun encrypt(plainText: String): String {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val iv = ByteArray(16)
            SecureRandom().nextBytes(iv)
            val ivSpec = IvParameterSpec(iv)
            
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            
            // Combine IV and encrypted bytes
            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)
            
            Base64.encodeToString(combined, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            plainText // Fallback in case of crypt error
        }
    }

    fun decrypt(encryptedText: String): String {
        return try {
            val combined = Base64.decode(encryptedText, Base64.DEFAULT)
            if (combined.size < 16) return encryptedText
            
            val iv = ByteArray(16)
            System.arraycopy(combined, 0, iv, 0, 16)
            
            val encryptedBytes = ByteArray(combined.size - 16)
            System.arraycopy(combined, 16, encryptedBytes, 0, encryptedBytes.size)
            
            val cipher = Cipher.getInstance(ALGORITHM)
            val ivSpec = IvParameterSpec(iv)
            
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            encryptedText // Fallback in case of decryption error
        }
    }
}
