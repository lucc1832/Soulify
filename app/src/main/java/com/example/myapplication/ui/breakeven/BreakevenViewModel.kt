package com.example.myapplication.ui.breakeven

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.entity.Category
import com.example.myapplication.data.entity.Goods
import kotlinx.coroutines.launch

class BreakevenViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val goodsDao = db.goodsDao()
    private val categoryDao = db.categoryDao()

    val allGoods: LiveData<List<Goods>> = goodsDao.getAllGoods()
    val allCategories: LiveData<List<Category>> = categoryDao.getAllCategories()

    fun addGoods(goods: Goods) = viewModelScope.launch {
        goodsDao.insert(goods)
    }
    
    fun updateGoods(goods: Goods) = viewModelScope.launch {
        goodsDao.update(goods)
    }

    fun deleteGoods(goods: Goods) = viewModelScope.launch {
        goodsDao.delete(goods)
    }
    
    // Init categories for demo
    fun initCategories() = viewModelScope.launch {
        // This check might not work as expected with LiveData inside coroutine without observing
        // But for now, we rely on manual management
    }

    fun addCategory(category: Category) = viewModelScope.launch {
        categoryDao.insert(category)
    }

    fun deleteCategory(category: Category) = viewModelScope.launch {
        categoryDao.delete(category)
    }

    fun updateCategory(category: Category) = viewModelScope.launch {
        categoryDao.update(category)
    }
    
    fun updateCategories(categories: List<Category>) = viewModelScope.launch {
        categoryDao.insertAll(categories)
    }
}
