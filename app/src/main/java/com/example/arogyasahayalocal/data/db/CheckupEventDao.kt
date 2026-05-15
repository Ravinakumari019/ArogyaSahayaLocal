package com.example.arogyasahayalocal.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.arogyasahayalocal.data.model.CheckupEvent

@Dao
interface CheckupEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CheckupEvent)

    @Update
    suspend fun updateEvent(event: CheckupEvent)

    @Delete
    suspend fun deleteEvent(event: CheckupEvent)

    @Query("SELECT * FROM checkup_event_table WHERE patientId = :patientId ORDER BY dateMillis ASC")
    fun getAllEvents(patientId: Int): LiveData<List<CheckupEvent>>

    @Query("SELECT * FROM checkup_event_table WHERE patientId = :patientId AND dateMillis >= :today ORDER BY dateMillis ASC")
    fun getUpcomingEvents(patientId: Int, today: Long): LiveData<List<CheckupEvent>>

    @Query("SELECT * FROM checkup_event_table WHERE patientId = :patientId AND dateMillis < :today ORDER BY dateMillis DESC")
    fun getPastEvents(patientId: Int, today: Long): LiveData<List<CheckupEvent>>
}