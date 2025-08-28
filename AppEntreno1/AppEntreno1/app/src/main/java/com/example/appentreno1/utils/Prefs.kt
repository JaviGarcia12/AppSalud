// app/src/main/java/com/example/appentreno1/util/Prefs.kt
package com.example.appentreno1.utils

import android.content.Context

object Prefs {
    private const val PREFS_NAME = "app_entreno_prefs"
    private const val KEY_IS_REGISTERED = "isRegistered"

    fun markAsRegistered(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_REGISTERED, true).apply()
    }

    fun isRegistered(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_REGISTERED, false)
    }
}
