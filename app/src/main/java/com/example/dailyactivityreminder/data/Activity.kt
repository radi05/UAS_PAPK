package com.example.dailyactivityreminder.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class Activity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "description")
    val description: String,
    
    @ColumnInfo(name = "date_time")
    val dateTime: Long, // timestamp dalam milliseconds
    
    @ColumnInfo(name = "is_notified")
    val isNotified: Boolean = false,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
