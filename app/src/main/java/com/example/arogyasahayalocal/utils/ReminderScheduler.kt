package com.example.arogyasahayalocal.utils

import android.content.Context
import androidx.work.*
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import com.example.arogyasahayalocal.data.model.CheckupEvent
import com.example.arogyasahayalocal.data.model.Medication
import com.example.arogyasahayalocal.worker.ReminderWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit


object ReminderScheduler {

    fun scheduleMedicationReminders(
        context: Context,
        medication: Medication,
        patientId: Int
    ) {
        val times = medication.reminderTimes.split(",")

        times.forEachIndexed { index, time ->
            val delayMinutes = calculateDelayMinutes(time.trim())
            if (delayMinutes < 0) return@forEachIndexed

            val inputData = workDataOf(
                ReminderWorker.KEY_MEDICATION_ID    to medication.id,
                ReminderWorker.KEY_MEDICATION_NAME  to medication.name,
                ReminderWorker.KEY_DOSAGE           to medication.dosage,
                ReminderWorker.KEY_MEAL_INSTRUCTION to medication.mealInstruction,
                ReminderWorker.KEY_SCHEDULED_TIME   to time.trim(),
                ReminderWorker.KEY_PATIENT_ID       to patientId,
                ReminderWorker.KEY_NOTIFICATION_ID  to (medication.id * 10 + index)
            )

            val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .setInputData(inputData)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(false)
                        .build()
                )
                .addTag("med_${medication.id}_$index")
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "med_${medication.id}_$index",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
    fun cancelMedicationReminders(context: Context, medicationId: Int) {
        // Cancel all reminder slots for this medication
        for (index in 0..3) {
            WorkManager.getInstance(context)
                .cancelUniqueWork("med_${medicationId}_$index")
        }
    }
    fun scheduleCheckupReminder(context: Context, event: CheckupEvent) {
        // Remind 1 day before at same time
        val reminderTime = event.dateMillis - TimeUnit.HOURS.toMillis(24)
        if (reminderTime < System.currentTimeMillis()) return

        val delay = reminderTime - System.currentTimeMillis()

        val inputData = workDataOf(
            ReminderWorker.KEY_MEDICATION_NAME  to "Checkup Tomorrow: ${event.title}",
            ReminderWorker.KEY_DOSAGE           to event.location,
            ReminderWorker.KEY_MEAL_INSTRUCTION to "AFTER",
            ReminderWorker.KEY_NOTIFICATION_ID  to (1000 + event.id)
        )

        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag("checkup_${event.id}")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "checkup_${event.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelCheckupReminder(context: Context, eventId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork("checkup_$eventId")
    }

    private fun calculateDelayMinutes(timeStr: String): Long {
        return try {
            // Parse format "08:00 AM" or "01:00 PM"
            val parts  = timeStr.trim().split(" ")
            val timeParts = parts[0].split(":")
            var hour   = timeParts[0].toInt()
            val minute = timeParts[1].toInt()
            val amPm   = if (parts.size > 1) parts[1] else "AM"

            if (amPm == "PM" && hour != 12) hour += 12
            if (amPm == "AM" && hour == 12) hour = 0

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
            }

            // If time already passed today, schedule for tomorrow
            if (target.before(now)) {
                target.add(Calendar.DAY_OF_MONTH, 1)
            }

            val diff = target.timeInMillis - now.timeInMillis
            TimeUnit.MILLISECONDS.toMinutes(diff)
        } catch (e: Exception) {
            -1L
        }
    }
}