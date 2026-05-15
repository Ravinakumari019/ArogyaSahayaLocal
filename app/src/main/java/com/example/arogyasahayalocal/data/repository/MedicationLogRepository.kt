package com.example.arogyasahayalocal.data.repository

import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.MedicationLogDao
import com.example.arogyasahayalocal.data.model.MedicationLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MedicationLogRepository(private val dao: MedicationLogDao) {

    fun getTodaysLogs(patientId: Int): LiveData<List<MedicationLog>> {
        val dateKey = getTodayKey()
        return dao.getTodaysLogs(patientId, dateKey)
    }

    fun countByStatus(patientId: Int, status: String): LiveData<Int> {
        val dateKey = getTodayKey()
        return dao.countByStatus(patientId, dateKey, status)
    }

    suspend fun insertLog(log: MedicationLog) = dao.insertLog(log)

    suspend fun updateLog(log: MedicationLog) = dao.updateLog(log)

    suspend fun getExistingLog(
        medicationId: Int,
        time: String,
        dateKey: String
    ): MedicationLog? = dao.getExistingLog(medicationId, time, dateKey)

    suspend fun getLogById(id: Int): MedicationLog? = dao.getLogById(id)

    suspend fun getTodaysLogsOnce(patientId: Int): List<MedicationLog> {
        val dateKey = getTodayKey()
        return dao.getTodaysLogsOnce(patientId, dateKey)
    }

    companion object {
        fun getTodayKey(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}