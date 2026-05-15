package com.example.arogyasahayalocal.data.repository

import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.CheckupEventDao
import com.example.arogyasahayalocal.data.model.CheckupEvent

class CheckupRepository(private val dao: CheckupEventDao) {

    fun getUpcomingEvents(patientId: Int): LiveData<List<CheckupEvent>> {
        val todayStart = System.currentTimeMillis()
        return dao.getUpcomingEvents(patientId, todayStart)
    }

    fun getPastEvents(patientId: Int): LiveData<List<CheckupEvent>> {
        val todayStart = System.currentTimeMillis()
        return dao.getPastEvents(patientId, todayStart)
    }

    fun getAllEvents(patientId: Int): LiveData<List<CheckupEvent>> =
        dao.getAllEvents(patientId)

    suspend fun insertEvent(event: CheckupEvent) = dao.insertEvent(event)

    suspend fun updateEvent(event: CheckupEvent) = dao.updateEvent(event)

    suspend fun deleteEvent(event: CheckupEvent) = dao.deleteEvent(event)
}