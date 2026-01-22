package com.example.dailyactivityreminder.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY date_time ASC")
    fun getAllActivities(): Flow<List<Activity>>
    
    @Insert
    suspend fun insertActivity(activity: Activity): Long
    
    @Delete
    suspend fun deleteActivity(activity: Activity)
    
    @Query("SELECT * FROM activities WHERE id = :activityId")
    suspend fun getActivityById(activityId: Long): Activity?
    
    @Query("DELETE FROM activities WHERE id = :activityId")
    suspend fun deleteActivityById(activityId: Long)
}
