package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.dao.CategoryDao
import com.example.myapplication.data.dao.GoodsDao
import com.example.myapplication.data.dao.AnniversaryDao
import com.example.myapplication.data.dao.HealthDao
import com.example.myapplication.data.dao.KitchenDao
import com.example.myapplication.data.entity.Category
import com.example.myapplication.data.entity.Goods
import com.example.myapplication.data.entity.AnniversaryEvent
import com.example.myapplication.data.entity.WeightRecord
import com.example.myapplication.data.entity.UserProfile
import com.example.myapplication.data.entity.Dish

@Database(entities = [Goods::class, Category::class, AnniversaryEvent::class, WeightRecord::class, UserProfile::class, Dish::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goodsDao(): GoodsDao
    abstract fun categoryDao(): CategoryDao
    abstract fun anniversaryDao(): AnniversaryDao
    abstract fun healthDao(): HealthDao
    abstract fun kitchenDao(): KitchenDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                // Pre-populate data logic can go here
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
