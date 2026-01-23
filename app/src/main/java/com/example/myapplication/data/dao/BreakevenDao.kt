package com.example.myapplication.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.entity.Category
import com.example.myapplication.data.entity.Goods

@Dao
interface GoodsDao {
    @Query("SELECT * FROM goods ORDER BY createdAt DESC")
    fun getAllGoods(): LiveData<List<Goods>>

    @Query("SELECT * FROM goods WHERE status = :status ORDER BY createdAt DESC")
    fun getGoodsByStatus(status: String): LiveData<List<Goods>>

    @Query("SELECT * FROM goods WHERE id = :id")
    suspend fun getGoodsById(id: Long): Goods?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goods: Goods): Long

    @Update
    suspend fun update(goods: Goods): Int

    @Delete
    suspend fun delete(goods: Goods): Int
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sort ASC")
    fun getAllCategories(): LiveData<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: Category): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<Category>): List<Long>

    @Delete
    suspend fun delete(category: Category): Int
    
    @Update
    suspend fun update(category: Category): Int
}
