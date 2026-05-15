package com.example.arogyasahayalocal.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.arogyasahayalocal.data.model.MedicationLog

@Dao
interface MedicationLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MedicationLog)

    @Update
    suspend fun updateLog(log: MedicationLog)

    // Get all logs for today
    @Query("SELECT * FROM medication_log_table WHERE patientId = :patientId AND dateKey = :dateKey ORDER BY scheduledTime ASC")
    fun getTodaysLogs(patientId: Int, dateKey: String): LiveData<List<MedicationLog>>

    // Get today's logs once (non-LiveData, for background work)
    @Query("SELECT * FROM medication_log_table WHERE patientId = :patientId AND dateKey = :dateKey")
    suspend fun getTodaysLogsOnce(patientId: Int, dateKey: String): List<MedicationLog>

    // Check if log already exists for this medicine + time + date
    @Query("SELECT * FROM medication_log_table WHERE medicationId = :medicationId AND scheduledTime = :time AND dateKey = :dateKey LIMIT 1")
    suspend fun getExistingLog(medicationId: Int, time: String, dateKey: String): MedicationLog?

    // Get log by id
    @Query("SELECT * FROM medication_log_table WHERE id = :id LIMIT 1")
    suspend fun getLogById(id: Int): MedicationLog?

    // Count by status for today
    @Query("SELECT COUNT(*) FROM medication_log_table WHERE patientId = :patientId AND dateKey = :dateKey AND status = :status")
    fun countByStatus(patientId: Int, dateKey: String, status: String): LiveData<Int>
}