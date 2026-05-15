package com.example.arogyasahayalocal.data.db
import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.arogyasahayalocal.data.model.Patient

@Dao
interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient)

    @Update
    suspend fun updatePatient(patient: Patient)

    @Query("SELECT * FROM patient_table LIMIT 1")
    fun getPatient(): LiveData<Patient?>

    @Query("SELECT * FROM patient_table LIMIT 1")
    suspend fun getPatientOnce(): Patient?

    @Delete
    suspend fun deletePatient(patient: Patient)
}