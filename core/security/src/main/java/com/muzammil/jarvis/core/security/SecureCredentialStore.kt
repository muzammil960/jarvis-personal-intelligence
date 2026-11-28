package com.muzammil.jarvis.core.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores sensitive string secrets (e.g. PC pairing token) encrypted with an AES key
 * held in the Android Keystore. Ciphertext is persisted in SharedPreferences.
 *
 * androidx.security:security-crypto (EncryptedSharedPreferences) is intentionally
 * not required; if Keystore is unavailable on a device/emulator, values fall back
 * to plain SharedPreferences so the app still runs (less secure — noted clearly).
 */
@Singleton
class SecureCredentialStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val keystoreAvailable: Boolean = try {
        ensureKey()
        true
    } catch (_: Exception) {
        false
    }

    fun storeSecret(key: String, value: String) {
        val payload = if (keystoreAvailable) {
            encrypt(value)
        } else {
            // Fallback: Keystore unavailable — store plaintext with a marker prefix.
            PLAIN_PREFIX + value
        }
        prefs.edit().putString(key, payload).apply()
    }

    fun getSecret(key: String): String? {
        val stored = prefs.getString(key, null) ?: return null
        return when {
            stored.startsWith(PLAIN_PREFIX) -> stored.removePrefix(PLAIN_PREFIX)
            keystoreAvailable -> decrypt(stored)
            else -> stored
        }
    }

    fun deleteSecret(key: String) {
        prefs.edit().remove(key).apply()
    }

    fun storePcPairingToken(token: String) = storeSecret(KEY_PC_PAIRING_TOKEN, token)

    fun getPcPairingToken(): String? = getSecret(KEY_PC_PAIRING_TOKEN)

    fun deletePcPairingToken() = deleteSecret(KEY_PC_PAIRING_TOKEN)

    private fun encrypt(plaintext: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = ByteBuffer.allocate(4 + iv.size + ciphertext.size)
            .putInt(iv.size)
            .put(iv)
            .put(ciphertext)
            .array()
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            val buffer = ByteBuffer.wrap(combined)
            val ivLength = buffer.int
            val iv = ByteArray(ivLength)
            buffer.get(iv)
            val ciphertext = ByteArray(buffer.remaining())
            buffer.get(ciphertext)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    private fun ensureKey() {
        getOrCreateKey()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE,
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        const val KEY_PC_PAIRING_TOKEN = "pc_pairing_token"

        private const val PREFS_NAME = "jarvis_secure_credentials"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "jarvis_credential_aes"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val PLAIN_PREFIX = "plain:"
    }
}
