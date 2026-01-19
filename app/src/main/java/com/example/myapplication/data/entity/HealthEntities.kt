package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_records")
data class WeightRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val userId: String, // "user1" or "user2"
    val date: String, // yyyy-MM-dd
    val weight: Double,
    val status: String, // normal, bloated, overate, bad_sleep
    
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val userId: String, // "user1"
    
    val height: Double, // cm
    val gender: Int, // 1: Male, 0: Female
    val birthYear: Int
)
