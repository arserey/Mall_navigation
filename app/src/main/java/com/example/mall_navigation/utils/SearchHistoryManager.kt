// com.example.mall_navigation/utils/SearchHistoryManager.kt
package com.example.mall_navigation.utils

import android.content.Context
import android.content.SharedPreferences

class SearchHistoryManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)
    private val KEY_HISTORY = "history"

    fun getHistory(): List<String> {
        val serialized = prefs.getString(KEY_HISTORY, "") ?: ""
        return if (serialized.isBlank()) emptyList()
        else serialized.split("||").filter { it.isNotBlank() }
    }

    fun addQuery(query: String) {
        if (query.isBlank()) return
        val current = getHistory().toMutableList()
        current.remove(query)          // убираем дубликат, если был
        current.add(0, query)          // новый запрос в начало
        while (current.size > 5) {
            current.removeAt(current.size - 1)
        }
        prefs.edit().putString(KEY_HISTORY, current.joinToString("||")).apply()
    }
}