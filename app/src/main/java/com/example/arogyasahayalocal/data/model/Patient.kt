package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_table")
data class Patient(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val age: Int,
    val gender: String,
    val conditions: String,      // stored as comma-separated e.g. "Diabetes,Hypertension"
    val allergies: String,
    val emergencyContacts: String // stored as JSON string
)