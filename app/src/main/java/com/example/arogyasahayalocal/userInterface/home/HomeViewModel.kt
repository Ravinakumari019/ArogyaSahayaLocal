package com.example.arogyasahayalocal.userInterface.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.MedicationLog
import com.example.arogyasahayalocal.data.model.VitalLog
import com.example.arogyasahayalocal.data.repository.MedicationLogRepository

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MedicationLogRepository
    private val vitalDao = AppDatabase.getDatabase(application).vitalLogDao()

    init {
        val dao = AppDatabase.getDatabase(application).medicationLogDao()
        repository = MedicationLogRepository(dao)
    }

    fun getTodaysLogs(patientId: Int): LiveData<List<MedicationLog>> =
        repository.getTodaysLogs(patientId)

    fun countTaken(patientId: Int): LiveData<Int> =
        repository.countByStatus(patientId, "TAKEN")

    fun countPending(patientId: Int): LiveData<Int> =
        repository.countByStatus(patientId, "PENDING")

    fun countSkipped(patientId: Int): LiveData<Int> =
        repository.countByStatus(patientId, "SKIPPED")

    fun getLatestVitals(patientId: Int): LiveData<VitalLog?> =
        vitalDao.getLatestVitals(patientId)
}