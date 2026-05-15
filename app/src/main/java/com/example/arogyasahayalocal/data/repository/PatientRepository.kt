package com.example.arogyasahayalocal.data.repository

import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.PatientDao
import com.example.arogyasahayalocal.data.model.Patient

class PatientRepository(private val patientDao: PatientDao) {

    fun getPatient(): LiveData<Patient?> =
        patientDao.getPatient()

    suspend fun getPatientOnce(): Patient? =
        patientDao.getPatientOnce()

    suspend fun insertPatient(patient: Patient) =
        patientDao.insertPatient(patient)

    suspend fun updatePatient(patient: Patient) =
        patientDao.updatePatient(patient)

    suspend fun deletePatient(patient: Patient) =
        patientDao.deletePatient(patient)
}