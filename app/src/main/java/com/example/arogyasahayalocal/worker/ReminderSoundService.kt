package com.example.arogyasahayalocal.worker

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.arogyasahayalocal.utils.LanguageHelper
import java.util.Locale

class ReminderSoundService : Service() {

    private var tts: TextToSpeech? = null

    companion object {
        const val EXTRA_MED_NAME  = "med_name"
        const val EXTRA_DOSAGE    = "dosage"
        const val EXTRA_MEAL      = "meal"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        initTTS()
    }

    private fun initTTS() {
        tts = TextToSpeech(applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                Log.d("ReminderSoundService", "TTS ready")
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val medName = intent?.getStringExtra(EXTRA_MED_NAME) ?: return START_NOT_STICKY
        val dosage  = intent.getStringExtra(EXTRA_DOSAGE)    ?: ""
        val meal    = intent.getStringExtra(EXTRA_MEAL)       ?: "AFTER"

        // Small delay to let TTS engine fully init
        android.os.Handler(mainLooper).postDelayed({
            speakReminder(medName, dosage, meal)
        }, 1000)

        return START_NOT_STICKY
    }

    private fun speakReminder(medName: String, dosage: String, meal: String) {
        val langCode = LanguageHelper.getSavedLanguage(applicationContext)

        val locale = when (langCode) {
            "kn" -> Locale("kn", "IN")
            "hi" -> Locale("hi", "IN")
            else -> Locale("en", "IN")
        }

        val mealText = when (meal) {
            "BEFORE" -> when (langCode) {
                "kn" -> "ಊಟದ ಮೊದಲು"
                "hi" -> "खाने से पहले"
                else -> "before food"
            }
            "WITH" -> when (langCode) {
                "kn" -> "ಊಟದ ಜೊತೆ"
                "hi" -> "खाने के साथ"
                else -> "with food"
            }
            else -> when (langCode) {
                "kn" -> "ಊಟದ ನಂತರ"
                "hi" -> "खाने के बाद"
                else -> "after food"
            }
        }

        val message = when (langCode) {
            "kn" -> buildKannadaMessage(medName, dosage, mealText)
            "hi" -> buildHindiMessage(medName, dosage, mealText)
            else -> buildEnglishMessage(medName, dosage, mealText)
        }

        tts?.let { engine ->
            val langResult = engine.setLanguage(locale)

            if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to English
                engine.language = Locale("en", "IN")
                val fallback = buildEnglishMessage(medName, dosage, "after food")
                engine.speak(fallback, TextToSpeech.QUEUE_FLUSH, null, "reminder_utterance")
            } else {
                engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "reminder_utterance")
            }

            // Stop service after speech completes
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    stopSelf()
                }
                override fun onError(utteranceId: String?) {
                    stopSelf()
                }
            })
        } ?: stopSelf()
    }

    private fun buildKannadaMessage(
        medName: String,
        dosage: String,
        mealText: String
    ) = "ಔಷಧಿ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯ! " +
            "$medName ಮಾತ್ರೆ ತೆಗೆದುಕೊಳ್ಳಿ. " +
            "ಪ್ರಮಾಣ $dosage. " +
            "$mealText ತೆಗೆದುಕೊಳ್ಳಿ."

    private fun buildHindiMessage(
        medName: String,
        dosage: String,
        mealText: String
    ) = "दवाई लेने का समय हो गया! " +
            "$medName की दवाई लें. " +
            "खुराक $dosage. " +
            "$mealText लें."

    private fun buildEnglishMessage(
        medName: String,
        dosage: String,
        mealText: String
    ) = "Time to take your medicine! " +
            "Please take $medName. " +
            "Dosage $dosage. " +
            "Take it $mealText."

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}