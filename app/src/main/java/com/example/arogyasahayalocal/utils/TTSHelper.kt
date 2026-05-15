package com.example.arogyasahayalocal.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

object TTSHelper {

    private var tts: TextToSpeech? = null
    private var isReady = false

    fun init(context: Context) {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                Log.d("TTSHelper", "TTS initialized successfully")
            } else {
                Log.e("TTSHelper", "TTS initialization failed")
            }
        }
    }

    fun speak(
        context: Context,
        medicationName: String,
        dosage: String,
        languageCode: String
    ) {
        if (tts == null) init(context)

        val locale = when (languageCode) {
            "kn" -> Locale("kn", "IN")
            "hi" -> Locale("hi", "IN")
            else -> Locale("en", "IN")
        }

        val message = buildMessage(medicationName, dosage, languageCode)

        tts?.let { engine ->
            val result = engine.setLanguage(locale)

            // If Kannada not supported fall back to English
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale("en", "IN")
                val fallbackMsg = buildMessage(medicationName, dosage, "en")
                engine.speak(fallbackMsg, TextToSpeech.QUEUE_FLUSH, null, "tts_reminder")
            } else {
                engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "tts_reminder")
            }
        }
    }

    private fun buildMessage(
        medicationName: String,
        dosage: String,
        languageCode: String
    ): String {
        return when (languageCode) {
            "kn" -> "ಗಮನಿಸಿ! $medicationName ಮಾತ್ರೆ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯವಾಗಿದೆ. ಪ್ರಮಾಣ: $dosage"
            "hi" -> "ध्यान दें! $medicationName की दवाई लेने का समय हो गया है। खुराक: $dosage"
            else -> "Reminder! It is time to take your $medicationName. Dosage: $dosage"
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}