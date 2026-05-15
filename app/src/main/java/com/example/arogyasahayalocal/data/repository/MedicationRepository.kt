package com.example.arogyasahayalocal.data.repository

import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.MedicationDao
import com.example.arogyasahayalocal.data.model.Medication

class MedicationRepository(private val medicationDao: MedicationDao) {

    fun getActiveMedications(patientId: Int): LiveData<List<Medication>> =
        medicationDao.getActiveMedications(patientId)

    fun getAllMedications(patientId: Int): LiveData<List<Medication>> =
        medicationDao.getAllMedications(patientId)

    suspend fun insertMedication(medication: Medication) =
        medicationDao.insertMedication(medication)

    suspend fun updateMedication(medication: Medication) =
        medicationDao.updateMedication(medication)

    suspend fun deleteMedication(medication: Medication) =
        medicationDao.deleteMedication(medication)

    suspend fun getMedicationById(id: Int): Medication? =
        medicationDao.getMedicationById(id)
}
