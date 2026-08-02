package com.example.mall_navigation.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("mall_prefs", Context.MODE_PRIVATE)

    fun saveUserId(userId: String) {
        prefs.edit().putString("userId", userId).apply()
    }

    fun getUserId(): String? = prefs.getString("userId", null)

    fun clear() {
        prefs.edit().remove("userId").apply()
    }

    fun isLoggedIn(): Boolean = getUserId() != null
}