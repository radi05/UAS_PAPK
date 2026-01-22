package com.example.dailyactivityreminder.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.dailyactivityreminder.data.Activity
import com.example.dailyactivityreminder.data.ActivityDatabase
import com.example.dailyactivityreminder.receiver.NotificationReceiver
import com.example.dailyactivityreminder.repository.ActivityRepository
import kotlinx.coroutines.launch

class ActivityViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: ActivityRepository
    val allActivities: LiveData<List<Activity>>
    
    private val _validationError = MutableLiveData<String?>()
    val validationError: LiveData<String?> = _validationError
    
    init {
        val activityDao = ActivityDatabase.getDatabase(application).activityDao()
        repository = ActivityRepository(activityDao)
        allActivities = repository.allActivities.asLiveData()
    }
    
    fun addActivity(description: String, dateTime: Long): Boolean {
        // Validasi input
        val validationResult = validateActivity(description, dateTime)
        if (!validationResult.isValid) {
            _validationError.value = validationResult.errorMessage
            return false
        }
        
        // Insert ke database
        viewModelScope.launch {
            val activity = Activity(
                description = description.trim(),
                dateTime = dateTime
            )
            val activityId = repository.insertActivity(activity)
            
            // Schedule notifikasi
            scheduleNotification(activityId, description, dateTime)
        }
        
        _validationError.value = null
        return true
    }
    
    fun updateActivity(activity: Activity, newDescription: String, newDateTime: Long): Boolean {
        // Validasi input
        val validationResult = validateActivity(newDescription, newDateTime)
        if (!validationResult.isValid) {
            _validationError.value = validationResult.errorMessage
            return false
        }
        
        // Delete old activity and create new one
        viewModelScope.launch {
            // Cancel old notification
            cancelNotification(activity.id)
            
            // Delete old activity
            repository.deleteActivity(activity)
            
            // Insert updated activity
            val updatedActivity = Activity(
                description = newDescription.trim(),
                dateTime = newDateTime
            )
            val newActivityId = repository.insertActivity(updatedActivity)
            
            // Schedule new notification
            scheduleNotification(newActivityId, newDescription, newDateTime)
        }
        
        _validationError.value = null
        return true
    }
    
    fun deleteActivity(activity: Activity) {
        viewModelScope.launch {
            repository.deleteActivity(activity)
            cancelNotification(activity.id)
        }
    }
    
    private fun validateActivity(description: String, dateTime: Long): ValidationResult {
        // Validasi deskripsi kosong atau hanya spasi
        if (description.isBlank()) {
            return ValidationResult(false, "Deskripsi tidak boleh kosong")
        }
        
        // Validasi panjang deskripsi
        if (description.length > 200) {
            return ValidationResult(false, "Deskripsi maksimal 200 karakter")
        }
        
        // Validasi tanggal dan waktu tidak di masa lampau
        if (dateTime <= System.currentTimeMillis()) {
            return ValidationResult(false, "Tanggal dan waktu harus di masa depan")
        }
        
        return ValidationResult(true, null)
    }
    
    private fun scheduleNotification(activityId: Long, description: String, dateTime: Long) {
        val alarmManager = getApplication<Application>()
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(getApplication(), NotificationReceiver::class.java).apply {
            putExtra("ACTIVITY_ID", activityId)
            putExtra("ACTIVITY_DESCRIPTION", description)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            activityId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Gunakan setExactAndAllowWhileIdle untuk Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    dateTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                dateTime,
                pendingIntent
            )
        }
    }
    
    private fun cancelNotification(activityId: Long) {
        val alarmManager = getApplication<Application>()
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(getApplication(), NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            activityId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    fun clearValidationError() {
        _validationError.value = null
    }
}
