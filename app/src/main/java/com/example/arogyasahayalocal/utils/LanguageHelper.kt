package com.example.arogyasahayalocal.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LanguageHelper {

    private const val PREF_NAME     = "language_prefs"
    private const val KEY_LANGUAGE  = "selected_language"

    // Supported languages
    val LANGUAGES = listOf(
        Language("en", "English", "English"),
        Language("kn", "ಕನ್ನಡ", "Kannada"),
        Language("hi", "हिंदी", "Hindi")
    )

    data class Language(
        val code        : String,
        val nativeName  : String,
        val englishName : String
    )

    fun saveLanguage(context: Context, languageCode: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, languageCode)
            .apply()
    }

    fun getSavedLanguage(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "") ?: ""
    }

    fun applyLanguage(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun isLanguageSelected(context: Context): Boolean {
        return getSavedLanguage(context).isNotEmpty()
    }
}
