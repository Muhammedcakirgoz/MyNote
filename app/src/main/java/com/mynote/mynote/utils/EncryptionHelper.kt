package com.mynote.mynote.utils

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object EncryptionHelper {
    
    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/ECB/PKCS5Padding"
    
    /**
     * Encrypts the given text using AES encryption with the provided password
     */
    fun encrypt(text: String, password: String): String {
        return try {
            val key = generateKey(password)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val encrypted = cipher.doFinal(text.toByteArray())
            Base64.encodeToString(encrypted, Base64.DEFAULT)
        } catch (e: Exception) {
            text // Return original if encryption fails
        }
    }
    
    /**
     * Decrypts the given encrypted text using the provided password
     */
    fun decrypt(encryptedText: String, password: String): String {
        return try {
            val key = generateKey(password)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key)
            val decoded = Base64.decode(encryptedText, Base64.DEFAULT)
            val decrypted = cipher.doFinal(decoded)
            String(decrypted)
        } catch (e: Exception) {
            encryptedText // Return encrypted text if decryption fails
        }
    }
    
    /**
     * Generates a 128-bit AES key from the password using SHA-256
     */
    private fun generateKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = password.toByteArray()
        digest.update(bytes, 0, bytes.size)
        val key = digest.digest()
        // Use first 128 bits (16 bytes) for AES-128
        return SecretKeySpec(key.copyOf(16), ALGORITHM)
    }
    
    /**
     * Validates if a password is strong enough
     */
    fun isStrongPassword(password: String): Boolean {
        return password.length >= 6
    }
}
