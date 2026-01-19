package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goods")
data class Goods(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    val type: String, // "expire" or "roi"
    val categoryId: String,
    
    val expireEnabled: Boolean,
    val expireDate: String?, // yyyy-MM-dd
    
    val buyDate: String, // yyyy-MM-dd
    val buyPrice: Double?,
    val roiCycleDays: Int?, // For ROI calculation
    
    val status: String = "using", // "using" or "archived"
    val channel: String = "",
    val note: String = "",
    
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Business Logic Helper
    fun getRoiProgress(): Float {
        if (buyPrice == null || roiCycleDays == null || roiCycleDays <= 0) return 0f
        // Calculate days used
        // Simplified: just return 0 for now, need DateUtils
        return 0f
    }
}

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val id: String, // UUID or simple string
    val name: String,
    val sort: Int
)
