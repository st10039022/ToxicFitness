package com.example.toxicfitness

import android.content.Context

object PreferenceUtil {
    private const val PREFS_NAME = "toxicfitness_prefs"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun isBiometricEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_BIOMETRIC_ENABLED, false)
    }
}
