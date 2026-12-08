package com.hamav.messenger.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ChatKeyStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("chat_keys", Context.MODE_PRIVATE)

    private val keysByChatId = MutableStateFlow<Map<String, String>>(loadAllKeys())

    private fun loadAllKeys(): Map<String, String> =
        prefs.all.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap()

    fun observeKeys(): StateFlow<Map<String, String>> = keysByChatId.asStateFlow()

    fun getKey(chatId: String): String? = keysByChatId.value[chatId]

    fun setKey(chatId: String, key: String?) {
        prefs.edit {
            if (key.isNullOrEmpty()) remove(chatId) else putString(chatId, key)
        }
        keysByChatId.update { current ->
            if (key.isNullOrEmpty()) current - chatId else current + (chatId to key)
        }
    }
    fun clearAllKeys() {
        prefs.edit { clear() }
        keysByChatId.value = emptyMap()
    }
}
