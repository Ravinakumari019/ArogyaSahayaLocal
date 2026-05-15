package com.example.arogyasahayalocal

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.arogyasahayalocal.utils.LanguageHelper

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If language not selected yet → go to language screen
        if (!LanguageHelper.isLanguageSelected(this)) {
            startActivity(Intent(this, LanguageSelectActivity::class.java))
            finish()
            return
        }

        // Apply saved language
        val lang = LanguageHelper.getSavedLanguage(this)
        LanguageHelper.applyLanguage(this, lang)

        setContentView(R.layout.activity_splash)
        supportActionBar?.hide()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2500)
    }
}
