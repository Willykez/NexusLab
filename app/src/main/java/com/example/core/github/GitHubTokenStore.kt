package com.example.core.github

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
 * Encrypts and stores the user-supplied GitHub Personal Access Token locally using
 * Android Keystore (AES-256-GCM). Preferences are excluded from backup & device transfer.
 */
class GitHubTokenStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun saveToken(rawToken: String) {
        val token = rawToken.trim()
        require(token.isNotEmpty()) { "Token cannot be blank" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))

        prefs.edit()
            .putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
            .putString(KEY_CIPHER, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    fun readToken(): String? {
        val ivB64 = prefs.getString(KEY_IV, null) ?: return null
        val cipherB64 = prefs.getString(KEY_CIPHER, null) ?: return null
        return try {
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val encrypted = Base64.decode(cipherB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            clear()
            null
        }
    }

    fun hasToken(): Boolean = prefs.contains(KEY_CIPHER) && prefs.contains(KEY_IV)

    fun saveAccount(account: GitHubAccount) {
        prefs.edit()
            .putString(KEY_LOGIN, account.login)
            .putString(KEY_NAME, account.displayName)
            .putString(KEY_BIO, account.bio)
            .putInt(KEY_PUBLIC_REPOS, account.publicRepos)
            .putInt(KEY_PRIVATE_REPOS, account.privateRepos)
            .putString(KEY_SCOPES, account.scopes.joinToString(","))
            .putInt(KEY_RATE_REM, account.rateLimitRemaining)
            .putInt(KEY_RATE_LIM, account.rateLimitLimit)
            .putLong(KEY_LAST_SYNC, account.lastSyncedAt)
            .apply()
    }

    fun readAccount(): GitHubAccount? {
        val login = prefs.getString(KEY_LOGIN, null) ?: return null
        val scopesRaw = prefs.getString(KEY_SCOPES, "").orEmpty()
        return GitHubAccount(
            login = login,
            displayName = prefs.getString(KEY_NAME, login).orEmpty().ifBlank { login },
            bio = prefs.getString(KEY_BIO, "").orEmpty(),
            publicRepos = prefs.getInt(KEY_PUBLIC_REPOS, 0),
            privateRepos = prefs.getInt(KEY_PRIVATE_REPOS, 0),
            scopes = scopesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            rateLimitRemaining = prefs.getInt(KEY_RATE_REM, -1),
            rateLimitLimit = prefs.getInt(KEY_RATE_LIM, -1),
            lastSyncedAt = prefs.getLong(KEY_LAST_SYNC, 0L)
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "github_secure_vault"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "nexuslab_github_pat_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private const val KEY_IV = "token_iv"
        private const val KEY_CIPHER = "token_cipher"
        private const val KEY_LOGIN = "acc_login"
        private const val KEY_NAME = "acc_name"
        private const val KEY_BIO = "acc_bio"
        private const val KEY_PUBLIC_REPOS = "acc_pub_repos"
        private const val KEY_PRIVATE_REPOS = "acc_priv_repos"
        private const val KEY_SCOPES = "acc_scopes"
        private const val KEY_RATE_REM = "acc_rate_rem"
        private const val KEY_RATE_LIM = "acc_rate_lim"
        private const val KEY_LAST_SYNC = "acc_last_sync"
    }
}
