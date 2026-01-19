package com.example.myapplication.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.entity.UserProfile
import com.example.myapplication.data.entity.WeightRecord

@Dao
interface HealthDao {
    @Query("SELECT * FROM weight_records WHERE userId = :userId ORDER BY date ASC")
    fun getRecords(userId: String): LiveData<List<WeightRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: WeightRecord): Long

    @Query("DELETE FROM weight_records WHERE userId = :userId AND date = :date")
    suspend fun deleteRecord(userId: String, date: String): Int

    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    suspend fun getUserProfile(userId: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile): Long
}
