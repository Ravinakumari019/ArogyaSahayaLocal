package com.example.arogyasahayalocal.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.arogyasahayalocal.data.model.Medication

@Dao
interface MedicationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication)

    @Update
    suspend fun updateMedication(medication: Medication)

    @Delete
    suspend fun deleteMedication(medication: Medication)

    @Query("SELECT * FROM medication_table WHERE patientId = :patientId AND isActive = 1")
    fun getActiveMedications(patientId: Int): LiveData<List<Medication>>

    @Query("SELECT * FROM medication_table WHERE patientId = :patientId")
    fun getAllMedications(patientId: Int): LiveData<List<Medication>>

    @Query("SELECT * FROM medication_table WHERE id = :id")
    suspend fun getMedicationById(id: Int): Medication?

    @Query("SELECT * FROM medication_table WHERE patientId = :patientId AND isActive = 1")
    suspend fun getActiveMedicationsOnce(patientId: Int): List<Medication>
}
