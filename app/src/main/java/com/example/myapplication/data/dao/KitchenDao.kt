package com.example.myapplication.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.entity.Dish

@Dao
interface KitchenDao {
    @Query("SELECT * FROM dishes WHERE catId = :catId ORDER BY sort ASC")
    fun getDishesByCategory(catId: String): LiveData<List<Dish>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: Dish): Long

    @Delete
    suspend fun deleteDish(dish: Dish): Int
}
