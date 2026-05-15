package com.example.arogyasahayalocal.utils

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.arogyasahayalocal.ArogyaApp
import com.example.arogyasahayalocal.MainActivity
import com.example.arogyasahayalocal.R

object NotificationHelper {

    fun showMedicationReminder(
        context: Context,
        medicationName: String,
        dosage: String,
        mealInstruction: String,
        notificationId: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mealText = when (mealInstruction) {
            "BEFORE" -> "Before food"
            "AFTER"  -> "After food"
            else     -> "With food"
        }

        val notification = NotificationCompat.Builder(context, ArogyaApp.CHANNEL_MEDICATION)
            .setSmallIcon(R.drawable.ic_medicine)
            .setContentTitle("💊 Time to take $medicationName")
            .setContentText("$dosage — $mealText")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Take $dosage of $medicationName\n$mealText")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(notificationId, notification)
    }
}