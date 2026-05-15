package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vital_log_table")
data class VitalLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val timestamp: Long,          // System.currentTimeMillis()
    val systolicBP: Int,          // e.g. 120
    val diastolicBP: Int,         // e.g. 80
    val heartRate: Int,           // e.g. 72
    val bloodGlucose: Float,      // e.g. 110.5
    val glucoseType: String       // "FASTING" or "POST_MEAL"
)