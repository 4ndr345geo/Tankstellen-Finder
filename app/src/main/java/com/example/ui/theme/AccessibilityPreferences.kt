package com.example.ui.theme

import android.content.Context
import android.provider.Settings

data class AccessibilitySettings(
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val reduceMotion: Boolean = false,
    val showDataTables: Boolean = false
)

class AccessibilityPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val appContext = context.applicationContext

    fun load(): AccessibilitySettings {
        val systemReduceMotion = try {
            Settings.Global.getFloat(
                appContext.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            ) == 0f
        } catch (_: Exception) {
            false
        }

        return AccessibilitySettings(
            highContrast = prefs.getBoolean(KEY_HIGH_CONTRAST, false),
            largeText = prefs.getBoolean(KEY_LARGE_TEXT, false),
            reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, systemReduceMotion),
            showDataTables = prefs.getBoolean(KEY_SHOW_DATA_TABLES, false)
        )
    }

    fun save(settings: AccessibilitySettings) {
        prefs.edit()
            .putBoolean(KEY_HIGH_CONTRAST, settings.highContrast)
            .putBoolean(KEY_LARGE_TEXT, settings.largeText)
            .putBoolean(KEY_REDUCE_MOTION, settings.reduceMotion)
            .putBoolean(KEY_SHOW_DATA_TABLES, settings.showDataTables)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "tankfinder_a11y_prefs"
        private const val KEY_HIGH_CONTRAST = "high_contrast"
        private const val KEY_LARGE_TEXT = "large_text"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_SHOW_DATA_TABLES = "show_data_tables"
    }
}
