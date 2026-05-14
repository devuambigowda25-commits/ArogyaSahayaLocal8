package com.example.arogyasahayalocal.utils

import android.content.Context

object Prefs {
    private const val PREFS_NAME = "app_prefs"
    private const val KEY_IS_LOGGED_IN = "isLoggedIn"

    fun saveLogin(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun logout(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().apply()
    }
}
