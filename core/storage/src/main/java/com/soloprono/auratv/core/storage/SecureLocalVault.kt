package com.soloprono.auratv.core.storage

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * On-device AES-256-GCM encrypted key-value storage backed by AndroidKeyStore.
 * Used for SMB2/3 NAS passwords and optional future BYOK AI keys so secrets
 * never leave the device in plaintext.
 */
class SecureLocalVault(context: Context, alias: String = DEFAULT_KEY_ALIAS) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val keyAlias = alias

    companion object {
        private const val PREFS_NAME = "aura_secure_vault"
        private const val DEFAULT_KEY_ALIAS = "aura_tv_local_vault_key_v1"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val PREFIX_ENC = "enc_v1:"
        private const val PREFIX_FALLBACK = "b64_v1:"
    }

    fun putSecret(key: String, value: String) {
        if (value.isEmpty()) {
            removeSecret(key)
            return
        }
        val encoded = encrypt(value)
        prefs.edit().putString(key, encoded).apply()
    }

    fun getSecret(key: String): String {
        val raw = prefs.getString(key, null) ?: return ""
        return decrypt(raw)
    }

    fun removeSecret(key: String) {
        prefs.edit().remove(key).apply()
    }

    private fun getOrCreateKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(keyAlias, null) as? SecretKey
            if (existing != null) return existing

            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGen.init(spec)
            keyGen.generateKey()
        } catch (_: Throwable) {
            null
        }
    }

    private fun encrypt(plainText: String): String {
        val key = getOrCreateKey()
        if (key != null) {
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, key)
                val iv = cipher.iv
                val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
                val combined = ByteArray(1 + iv.size + cipherBytes.size)
                combined[0] = iv.size.toByte()
                System.arraycopy(iv, 0, combined, 1, iv.size)
                System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
                return PREFIX_ENC + Base64.encodeToString(combined, Base64.NO_WRAP)
            } catch (_: Throwable) {
                // Fallback below on devices/JVM test runners without AndroidKeyStore
            }
        }
        return PREFIX_FALLBACK + Base64.encodeToString(plainText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    private fun decrypt(stored: String): String {
        return when {
            stored.startsWith(PREFIX_ENC) -> {
                try {
                    val key = getOrCreateKey() ?: return ""
                    val combined = Base64.decode(stored.removePrefix(PREFIX_ENC), Base64.NO_WRAP)
                    if (combined.size < 2) return ""
                    val ivLen = combined[0].toInt() and 0xFF
                    if (combined.size <= 1 + ivLen) return ""
                    val iv = combined.copyOfRange(1, 1 + ivLen)
                    val cipherBytes = combined.copyOfRange(1 + ivLen, combined.size)
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                    String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
                } catch (_: Throwable) {
                    ""
                }
            }
            stored.startsWith(PREFIX_FALLBACK) -> {
                try {
                    String(Base64.decode(stored.removePrefix(PREFIX_FALLBACK), Base64.NO_WRAP), Charsets.UTF_8)
                } catch (_: Throwable) {
                    ""
                }
            }
            else -> ""
        }
    }
}
