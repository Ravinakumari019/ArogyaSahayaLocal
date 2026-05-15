package com.example.arogyasahayalocal.data.repository


import androidx.lifecycle.LiveData
import com.example.arogyasahayalocal.data.db.VitalLogDao
import com.example.arogyasahayalocal.data.model.VitalLog

class VitalsRepository(private val vitalLogDao: VitalLogDao) {

    fun getAllVitals(patientId: Int): LiveData<List<VitalLog>> =
        vitalLogDao.getAllVitals(patientId)

    fun getLast7DaysVitals(patientId: Int): LiveData<List<VitalLog>> {
        val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
        return vitalLogDao.getLast7DaysVitals(patientId, sevenDaysAgo)
    }

    suspend fun insertVitalLog(vitalLog: VitalLog) =
        vitalLogDao.insertVitalLog(vitalLog)

    suspend fun deleteVitalLog(vitalLog: VitalLog) =
        vitalLogDao.deleteVitalLog(vitalLog)
}