package com.alita.ai

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** API keys live only in encrypted storage on the device. They are never compiled into the APK. */
object SecureKeys {
    private fun prefs(ctx: Context) = EncryptedSharedPreferences.create(
        ctx,
        "alita_secure_keys",
        MasterKey.Builder(ctx).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun get(ctx: Context, provider: String): String =
        prefs(ctx).getString(provider, "") ?: ""

    fun put(ctx: Context, provider: String, value: String) {
        prefs(ctx).edit().putString(provider, value.trim()).apply()
    }
}
