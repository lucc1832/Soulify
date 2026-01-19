package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dishes")
data class Dish(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val catId: String,
    val name: String,
    val description: String,
    val price: Double,
    val image: String,
    val sort: Int = 0
)
