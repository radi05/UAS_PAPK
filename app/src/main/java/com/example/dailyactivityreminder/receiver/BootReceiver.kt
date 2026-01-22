package com.example.dailyactivityreminder.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.dailyactivityreminder.data.Activity
import com.example.dailyactivityreminder.data.ActivityDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule semua notifikasi yang belum lewat
            rescheduleNotifications(context)
        }
    }
    
    private fun rescheduleNotifications(context: Context) {
        // Implementasi akan mengambil semua activity dari database
        // dan menjadwalkan ulang notifikasi yang belum lewat
        CoroutineScope(Dispatchers.IO).launch {
            val database = ActivityDatabase.getDatabase(context)
            val activities = database.activityDao().getAllActivities().first()
            
            val currentTime = System.currentTimeMillis()
            activities.filter { it.dateTime > currentTime }.forEach { activity ->
                scheduleNotificationForActivity(context, activity)
            }
        }
    }
    
    private fun scheduleNotificationForActivity(context: Context, activity: Activity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("ACTIVITY_ID", activity.id)
            putExtra("ACTIVITY_DESCRIPTION", activity.description)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            activity.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    activity.dateTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                activity.dateTime,
                pendingIntent
            )
        }
    }
}
