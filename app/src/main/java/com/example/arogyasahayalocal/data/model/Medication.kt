package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_table")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val name: String,
    val dosage: String,           // e.g. "500mg"
    val mealInstruction: String,  // "BEFORE" / "AFTER" / "WITH"
    val reminderTimes: String,    // JSON array e.g. ["08:00","13:00","20:00"]
    val isActive: Boolean = true
)