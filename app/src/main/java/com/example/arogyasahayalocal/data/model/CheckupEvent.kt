package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checkup_event_table")
data class CheckupEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: Int,
    val title: String,           // e.g. "Doctor Checkup"
    val location: String,        // e.g. "City Hospital, Ward 3"
    val dateMillis: Long,        // date of checkup
    val timeMillis: Long,        // time of checkup
    val notes: String,           // any extra notes
    val isAttended: Boolean = false
)