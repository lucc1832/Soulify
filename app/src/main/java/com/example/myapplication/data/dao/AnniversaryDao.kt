package com.example.myapplication.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.entity.AnniversaryEvent

@Dao
interface AnniversaryDao {
    @Query("SELECT * FROM anniversary_events ORDER BY isImportant DESC, date ASC")
    fun getAllEvents(): LiveData<List<AnniversaryEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AnniversaryEvent): Long
    
    @Delete
    suspend fun delete(event: AnniversaryEvent): Int
}
