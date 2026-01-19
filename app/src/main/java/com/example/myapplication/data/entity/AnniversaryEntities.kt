package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anniversary_events")
data class AnniversaryEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val title: String,
    val date: String, // yyyy-MM-dd
    val isImportant: Boolean = false,
    
    val createdAt: Long = System.currentTimeMillis()
)
