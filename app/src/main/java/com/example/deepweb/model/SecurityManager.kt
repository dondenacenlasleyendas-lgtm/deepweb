package com.example.deepweb.model

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurityManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "security_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun setPin(pin: String) {
        sharedPreferences.edit().putString("app_pin", pin).apply()
    }

    fun getPin(): String? {
        return sharedPreferences.getString("app_pin", null)
    }

    fun isPinSet(): Boolean {
        return getPin() != null
    }

    fun verifyPin(input: String): Boolean {
        return getPin() == input
    }
}
