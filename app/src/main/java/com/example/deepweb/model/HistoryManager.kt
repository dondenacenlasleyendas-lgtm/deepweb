package com.example.deepweb.model

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

data class HistoryItem(
    val url: String,
    val title: String,
    val timestamp: Long = Date().time
)

class HistoryManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "encrypted_history",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    fun getHistory(): List<HistoryItem> {
        val json = sharedPreferences.getString("history_list", null) ?: return emptyList()
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return gson.fromJson<List<HistoryItem>>(json, type).sortedByDescending { it.timestamp }
    }

    fun addVisit(url: String, title: String) {
        if (url.isBlank() || url == "about:blank") return
        
        val history = getHistory().toMutableList()
        // Remove previous entry for same URL to move it to top
        history.removeAll { it.url == url }
        history.add(0, HistoryItem(url, title))
        
        // Keep only last 50 items
        val limitedHistory = if (history.size > 50) history.take(50) else history
        saveHistory(limitedHistory)
    }

    fun clearHistory() {
        saveHistory(emptyList())
    }

    private fun saveHistory(history: List<HistoryItem>) {
        val json = gson.toJson(history)
        sharedPreferences.edit().putString("history_list", json).apply()
    }
}
