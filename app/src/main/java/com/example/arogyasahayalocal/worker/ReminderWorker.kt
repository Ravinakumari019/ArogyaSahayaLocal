package com.example.arogyasahayalocal.worker

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.arogyasahayalocal.ArogyaApp
import com.example.arogyasahayalocal.MainActivity
import com.example.arogyasahayalocal.R
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.MedicationLog
import com.example.arogyasahayalocal.data.repository.MedicationLogRepository
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val medicationId    = inputData.getInt(KEY_MEDICATION_ID, -1)
        val medicationName  = inputData.getString(KEY_MEDICATION_NAME)  ?: return Result.failure()
        val dosage          = inputData.getString(KEY_DOSAGE)           ?: return Result.failure()
        val mealInstruction = inputData.getString(KEY_MEAL_INSTRUCTION) ?: return Result.failure()
        val scheduledTime   = inputData.getString(KEY_SCHEDULED_TIME)   ?: return Result.failure()
        val patientId       = inputData.getInt(KEY_PATIENT_ID, 1)
        val notificationId  = inputData.getInt(KEY_NOTIFICATION_ID, 0)

        // Create today's log entry as PENDING
        val dao        = AppDatabase.getDatabase(applicationContext).medicationLogDao()
        val repository = MedicationLogRepository(dao)
        val dateKey    = MedicationLogRepository.getTodayKey()

        val existingLog = repository.getExistingLog(medicationId, scheduledTime, dateKey)
        val logId: Int

        if (existingLog == null) {
            val log = MedicationLog(
                medicationId   = medicationId,
                patientId      = patientId,
                medicationName = medicationName,
                dosage         = dosage,
                scheduledTime  = scheduledTime,
                dateKey        = dateKey,
                status         = "PENDING"
            )
            dao.insertLog(log)
            // Get the inserted log's id
            val inserted = repository.getExistingLog(medicationId, scheduledTime, dateKey)
            logId = inserted?.id ?: notificationId
        } else {
            logId = existingLog.id
        }

        // Show notification with Taken/Skipped action buttons
        showNotificationWithActions(
            medicationName  = medicationName,
            dosage          = dosage,
            mealInstruction = mealInstruction,
            notificationId  = notificationId,
            logId           = logId
        )

        // Start TTS service to speak the reminder aloud
        val ttsIntent = Intent(applicationContext, ReminderSoundService::class.java).apply {
            putExtra(ReminderSoundService.EXTRA_MED_NAME, medicationName)
            putExtra(ReminderSoundService.EXTRA_DOSAGE,   dosage)
            putExtra(ReminderSoundService.EXTRA_MEAL,     mealInstruction)
        }
        applicationContext.startService(ttsIntent)

        return Result.success()
    }

    private fun showNotificationWithActions(
        medicationName: String,
        dosage: String,
        mealInstruction: String,
        notificationId: Int,
        logId: Int
    ) {
        val mealText = when (mealInstruction) {
            "BEFORE" -> "Before food"
            "AFTER"  -> "After food"
            else     -> "With food"
        }

        // Open app intent
        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openPending = PendingIntent.getActivity(
            applicationContext, notificationId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // TAKEN action intent
        val takenIntent = Intent(applicationContext, MedicationActionReceiver::class.java).apply {
            action = MedicationActionReceiver.ACTION_TAKEN
            putExtra(MedicationActionReceiver.EXTRA_LOG_ID, logId)
            putExtra(MedicationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val takenPending = PendingIntent.getBroadcast(
            applicationContext,
            logId * 10,
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // SKIPPED action intent
        val skippedIntent = Intent(applicationContext, MedicationActionReceiver::class.java).apply {
            action = MedicationActionReceiver.ACTION_SKIPPED
            putExtra(MedicationActionReceiver.EXTRA_LOG_ID, logId)
            putExtra(MedicationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val skippedPending = PendingIntent.getBroadcast(
            applicationContext,
            logId * 10 + 1,
            skippedIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext, ArogyaApp.CHANNEL_MEDICATION
        )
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
            .setContentIntent(openPending)
            .addAction(
                R.drawable.ic_medicine,
                "✅ Taken",
                takenPending
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "❌ Skipped",
                skippedPending
            )
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(notificationId, notification)
    }

    companion object {
        const val KEY_MEDICATION_ID     = "medication_id"
        const val KEY_MEDICATION_NAME   = "medication_name"
        const val KEY_DOSAGE            = "dosage"
        const val KEY_MEAL_INSTRUCTION  = "meal_instruction"
        const val KEY_SCHEDULED_TIME    = "scheduled_time"
        const val KEY_PATIENT_ID        = "patient_id"
        const val KEY_NOTIFICATION_ID   = "notification_id"
    }
}