package com.example.arogyasahayalocal

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.arogyasahayalocal.utils.TTSHelper

class ArogyaApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        // Pre-initialize TTS engine on app start
        TTSHelper.init(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val medicationChannel = NotificationChannel(
                CHANNEL_MEDICATION,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminds you to take your medicines on time"
                enableVibration(true)
                enableLights(true)
            }

            val campChannel = NotificationChannel(
                CHANNEL_HEALTH_CAMP,
                "Health Camp Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Upcoming health camp and ASHA visit notifications"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(medicationChannel)
            manager.createNotificationChannel(campChannel)
        }
    }

    override fun onTerminate() {
        TTSHelper.shutdown()
        super.onTerminate()
    }

    companion object {
        const val CHANNEL_MEDICATION  = "medication_reminders"
        const val CHANNEL_HEALTH_CAMP = "health_camp_alerts"
    }
}