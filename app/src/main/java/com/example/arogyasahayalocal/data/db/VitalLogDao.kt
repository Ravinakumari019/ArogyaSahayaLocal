package com.example.arogyasahayalocal.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.arogyasahayalocal.data.model.VitalLog

@Dao
interface VitalLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalLog(vitalLog: VitalLog)

    @Delete
    suspend fun deleteVitalLog(vitalLog: VitalLog)

    @Query("SELECT * FROM vital_log_table WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun getAllVitals(patientId: Int): LiveData<List<VitalLog>>

    @Query("SELECT * FROM vital_log_table WHERE patientId = :patientId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestVitals(patientId: Int): LiveData<VitalLog?>

    @Query("""
        SELECT * FROM vital_log_table 
        WHERE patientId = :patientId 
        AND timestamp >= :sevenDaysAgo 
        ORDER BY timestamp ASC
    """)
    fun getLast7DaysVitals(patientId: Int, sevenDaysAgo: Long): LiveData<List<VitalLog>>
}