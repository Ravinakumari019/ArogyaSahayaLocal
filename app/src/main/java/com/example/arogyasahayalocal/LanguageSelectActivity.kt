package com.example.arogyasahayalocal

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.arogyasahayalocal.databinding.ActivityLanguageSelectBinding
import com.example.arogyasahayalocal.utils.LanguageHelper

class LanguageSelectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLanguageSelectBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        binding.cardEnglish.setOnClickListener { selectLanguage("en") }
        binding.cardKannada.setOnClickListener { selectLanguage("kn") }
        binding.cardHindi.setOnClickListener   { selectLanguage("hi") }
    }

    private fun selectLanguage(code: String) {
        LanguageHelper.saveLanguage(this, code)
        LanguageHelper.applyLanguage(this, code)

        // Go to splash
        startActivity(Intent(this, SplashActivity::class.java))
        finish()
    }
}
