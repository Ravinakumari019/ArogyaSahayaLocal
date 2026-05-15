package com.example.arogyasahayalocal.userInterface.vitals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.VitalLog
import com.example.arogyasahayalocal.data.repository.VitalsRepository
import kotlinx.coroutines.launch

class VitalsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VitalsRepository
    private var allVitals: LiveData<List<VitalLog>>? = null
    private var last7Days: LiveData<List<VitalLog>>? = null

    init {
        val dao = AppDatabase.getDatabase(application).vitalLogDao()
        repository = VitalsRepository(dao)
    }

    fun getAllVitals(patientId: Int): LiveData<List<VitalLog>> {
        if (allVitals == null) {
            allVitals = repository.getAllVitals(patientId)
        }
        return allVitals!!
    }

    fun getLast7DaysVitals(patientId: Int): LiveData<List<VitalLog>> {
        if (last7Days == null) {
            last7Days = repository.getLast7DaysVitals(patientId)
        }
        return last7Days!!
    }

    fun saveVitalLog(vitalLog: VitalLog) = viewModelScope.launch {
        repository.insertVitalLog(vitalLog)
    }

    fun deleteVitalLog(vitalLog: VitalLog) = viewModelScope.launch {
        repository.deleteVitalLog(vitalLog)
    }
}