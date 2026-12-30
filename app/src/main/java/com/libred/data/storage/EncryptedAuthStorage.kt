package com.libred.data.storage

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class EncryptedAuthStorage(
    context: Context,
) : AuthStorage {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val keyStore =
        KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }

    override fun hasStoredAuth(): Boolean = prefs.contains(PAYLOAD_KEY)

    @Synchronized
    override fun load(): StoredAuth? {
        val encoded = prefs.getString(PAYLOAD_KEY, null) ?: return null

        return runCatching {
            val separator = encoded.indexOf(':')
            check(separator > 0 && separator < encoded.lastIndex)

            val iv = Base64.decode(encoded.substring(0, separator), Base64.NO_WRAP)
            val encrypted = Base64.decode(encoded.substring(separator + 1), Base64.NO_WRAP)
            val key = existingKey() ?: error("Missing key")

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            val plain = cipher.doFinal(encrypted).toString(Charsets.UTF_8)

            json.decodeFromString<StoredAuth>(plain)
        }.getOrElse {
            prefs.edit().remove(PAYLOAD_KEY).apply()
            runCatching { keyStore.deleteEntry(KEY_ALIAS) }
            null
        }
    }

    @Synchronized
    override fun save(auth: StoredAuth) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())

        val encrypted = cipher.doFinal(json.encodeToString(auth).toByteArray(Charsets.UTF_8))
        val payload =
            Base64.encodeToString(cipher.iv, Base64.NO_WRAP) +
                ":" +
                Base64.encodeToString(encrypted, Base64.NO_WRAP)

        prefs.edit().putString(PAYLOAD_KEY, payload).apply()
    }

    @Synchronized
    override fun clear() {
        prefs.edit().remove(PAYLOAD_KEY).apply()
    }

    private fun existingKey(): SecretKey? = (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey

    private fun getOrCreateKey(): SecretKey =
        existingKey()
            ?: KeyGenerator
                .getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                .apply {
                    init(
                        KeyGenParameterSpec
                            .Builder(
                                KEY_ALIAS,
                                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                            .setRandomizedEncryptionRequired(true)
                            .build(),
                    )
                }.generateKey()

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val PREFS_NAME = "libredrzd_auth"
        const val PAYLOAD_KEY = "auth"
        const val KEY_ALIAS = "libredrzd_auth_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_LENGTH_BITS = 128
    }
}
