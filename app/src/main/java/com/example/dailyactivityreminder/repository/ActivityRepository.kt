package com.example.dailyactivityreminder.repository

import com.example.dailyactivityreminder.data.Activity
import com.example.dailyactivityreminder.data.ActivityDao
import kotlinx.coroutines.flow.Flow

class ActivityRepository(private val activityDao: ActivityDao) {
    
    val allActivities: Flow<List<Activity>> = activityDao.getAllActivities()
    
    suspend fun insertActivity(activity: Activity): Long {
        return activityDao.insertActivity(activity)
    }
    
    suspend fun deleteActivity(activity: Activity) {
        activityDao.deleteActivity(activity)
    }
    
    suspend fun getActivityById(activityId: Long): Activity? {
        return activityDao.getActivityById(activityId)
    }
    
    suspend fun deleteActivityById(activityId: Long) {
        activityDao.deleteActivityById(activityId)
    }
}
