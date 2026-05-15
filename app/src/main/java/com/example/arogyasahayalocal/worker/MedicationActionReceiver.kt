package com.example.arogyasahayalocal.worker

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.arogyasahayalocal.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MedicationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val logId          = intent.getIntExtra(EXTRA_LOG_ID, -1)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)

        if (logId == -1) return

        val newStatus = when (intent.action) {
            ACTION_TAKEN   -> "TAKEN"
            ACTION_SKIPPED -> "SKIPPED"
            else           -> return
        }

        // Update log status in DB
        CoroutineScope(Dispatchers.IO).launch {
            val dao = AppDatabase.getDatabase(context).medicationLogDao()
            val log = dao.getLogById(logId) ?: return@launch
            dao.updateLog(log.copy(status = newStatus))
        }

        // Dismiss notification
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.cancel(notificationId)

        // Show toast feedback
        val message = if (newStatus == "TAKEN") "✅ Medicine marked as Taken!"
        else "❌ Medicine marked as Skipped"
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val ACTION_TAKEN          = "com.example.arogyasahayalocal.ACTION_TAKEN"
        const val ACTION_SKIPPED        = "com.example.arogyasahayalocal.ACTION_SKIPPED"
        const val EXTRA_LOG_ID          = "extra_log_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}