package com.example.arogyasahayalocal

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.arogyasahayalocal.databinding.ActivityMainBinding
import com.example.arogyasahayalocal.utils.FontHelper
import com.example.arogyasahayalocal.utils.LanguageHelper
import android.speech.tts.TextToSpeech
import android.content.Intent

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
private val ttsCheckLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != TextToSpeech.Engine.CHECK_VOICE_DATA_PASS) {
            // TTS data missing — prompt install
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
            startActivity(installIntent)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved language
        val lang = LanguageHelper.getSavedLanguage(this)
        if (lang.isNotEmpty()) {
            LanguageHelper.applyLanguage(this, lang)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Setup Navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbar.title = destination.label
        }

        // Check if TTS data is installed, prompt download if missing
        val ttsCheck = Intent(TextToSpeech.Engine.ACTION_CHECK_TTS_DATA)
        ttsCheckLauncher.launch(ttsCheck)
    }

    override fun attachBaseContext(newBase: Context) {
        // Apply both language and font scale
        val lang = LanguageHelper.getSavedLanguage(newBase)
        val langContext = if (lang.isNotEmpty())
            LanguageHelper.applyLanguage(newBase, lang)
        else newBase

        val fontContext = FontHelper.applyFontScale(langContext)
        super.attachBaseContext(fontContext)
    }
}
