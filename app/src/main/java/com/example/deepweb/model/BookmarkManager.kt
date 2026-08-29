package com.example.deepweb.model

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class BookmarkManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "encrypted_bookmarks",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    fun getBookmarks(): List<DeepWebLink> {
        val json = sharedPreferences.getString("bookmarks", null) ?: return emptyList()
        val type = object : TypeToken<List<DeepWebLink>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addBookmark(link: DeepWebLink) {
        val bookmarks = getBookmarks().toMutableList()
        if (bookmarks.none { it.url == link.url }) {
            bookmarks.add(link)
            saveBookmarks(bookmarks)
        }
    }

    fun removeBookmark(url: String) {
        val bookmarks = getBookmarks().toMutableList()
        bookmarks.removeAll { it.url == url }
        saveBookmarks(bookmarks)
    }

    private fun saveBookmarks(bookmarks: List<DeepWebLink>) {
        val json = gson.toJson(bookmarks)
        sharedPreferences.edit().putString("bookmarks", json).apply()
    }
}
