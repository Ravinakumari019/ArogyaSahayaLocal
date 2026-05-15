package com.example.arogyasahayalocal.userInterface.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.db.AppDatabase
import com.example.arogyasahayalocal.data.model.CheckupEvent
import com.example.arogyasahayalocal.data.repository.CheckupRepository
import kotlinx.coroutines.launch

class CheckupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CheckupRepository

    init {
        val dao = AppDatabase.getDatabase(application).checkupEventDao()
        repository = CheckupRepository(dao)
    }

    fun getUpcomingEvents(patientId: Int): LiveData<List<CheckupEvent>> =
        repository.getUpcomingEvents(patientId)

    fun getPastEvents(patientId: Int): LiveData<List<CheckupEvent>> =
        repository.getPastEvents(patientId)

    fun addEvent(event: CheckupEvent) = viewModelScope.launch {
        repository.insertEvent(event)
    }

    fun markAttended(event: CheckupEvent) = viewModelScope.launch {
        repository.updateEvent(event.copy(isAttended = true))
    }

    fun deleteEvent(event: CheckupEvent) = viewModelScope.launch {
        repository.deleteEvent(event)
    }
}