package com.example.arogyasahayalocal.userInterface.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.Patient
import com.example.arogyasahayalocal.data.repository.PatientRepository
import kotlinx.coroutines.launch

class PatientViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PatientRepository
    val patient: LiveData<Patient?>

    init {
        val dao = AppDatabase.getDatabase(application).patientDao()
        repository = PatientRepository(dao)
        patient = repository.getPatient()
    }

    fun savePatient(patient: Patient) = viewModelScope.launch {
        val existing = repository.getPatientOnce()
        if (existing == null) {
            repository.insertPatient(patient)
        } else {
            repository.updatePatient(patient.copy(id = existing.id))
        }
    }
}