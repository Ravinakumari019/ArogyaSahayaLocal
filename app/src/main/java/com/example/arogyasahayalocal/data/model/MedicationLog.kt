package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_log_table")
data class MedicationLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val medicationId: Int,
    val patientId: Int,
    val medicationName: String,
    val dosage: String,
    val scheduledTime: String,       // e.g. "08:00 AM"
    val dateKey: String,             // e.g. "2026-05-12" (today's date)
    val status: String = "PENDING",  // PENDING / TAKEN / SKIPPED
    val timestamp: Long = System.currentTimeMillis()
)