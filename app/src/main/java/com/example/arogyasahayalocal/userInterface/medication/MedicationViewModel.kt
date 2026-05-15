package com.example.arogyasahayalocal.userInterface.medication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.Medication
import com.example.arogyasahayalocal.data.repository.MedicationRepository
import kotlinx.coroutines.launch

class MedicationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MedicationRepository
    private var medications: LiveData<List<Medication>>? = null

    init {
        val dao = AppDatabase.getDatabase(application).medicationDao()
        repository = MedicationRepository(dao)
    }

    fun getMedications(patientId: Int): LiveData<List<Medication>> {
        if (medications == null) {
            medications = repository.getActiveMedications(patientId)
        }
        return medications!!
    }

    fun addMedication(medication: Medication) = viewModelScope.launch {
        repository.insertMedication(medication)
    }

    fun deleteMedication(medication: Medication) = viewModelScope.launch {
        repository.deleteMedication(medication)
    }

    fun updateMedication(medication: Medication) = viewModelScope.launch {
        repository.updateMedication(medication)
    }
}