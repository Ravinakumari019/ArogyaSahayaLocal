package com.example.arogyasahayalocal.utils

import android.content.Context
import android.content.res.Configuration

object FontHelper {

    private const val PREF_NAME  = "font_prefs"
    private const val KEY_SCALE  = "font_scale"

    // Font scale options
    const val SCALE_NORMAL  = 1.0f   // Default
    const val SCALE_LARGE   = 1.3f   // Large
    const val SCALE_XLARGE  = 1.6f   // Extra Large

    fun saveFontScale(context: Context, scale: Float) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_SCALE, scale)
            .apply()
    }

    fun getSavedFontScale(context: Context): Float {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_SCALE, SCALE_NORMAL)
    }

    fun applyFontScale(context: Context): Context {
        val scale  = getSavedFontScale(context)
        val config = Configuration(context.resources.configuration)
        config.fontScale = scale
        return context.createConfigurationContext(config)
    }

    fun getFontScaleLabel(scale: Float): String {
        return when (scale) {
            SCALE_LARGE  -> "Large"
            SCALE_XLARGE -> "Extra Large"
            else         -> "Normal"
        }
    }
}