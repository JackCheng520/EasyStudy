package com.easystudy.app.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureApiKeyStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "easy_study_secure",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun getApiKey(): String = prefs.getString(KEY, "") ?: ""

    fun setApiKey(key: String) {
        prefs.edit().apply {
            if (key.isBlank()) remove(KEY) else putString(KEY, key.trim())
        }.apply()
    }

    companion object {
        private const val KEY = "easy_study_api_key"
    }
}
