package com.example.myapplication.ui.kitchen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.entity.Dish
import kotlinx.coroutines.launch

class KitchenViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).kitchenDao()

    private val _currentCatId = MutableLiveData("hot")
    
    val currentDishes: LiveData<List<Dish>> = _currentCatId.switchMap { catId ->
        dao.getDishesByCategory(catId)
    }

    fun setCategory(catId: String) {
        _currentCatId.value = catId
    }

    fun addDish(dish: Dish) = viewModelScope.launch {
        dao.insertDish(dish)
    }
    
    // Init mocks
    fun initMocks() = viewModelScope.launch {
        if (dao.getDishesByCategory("hot").value.isNullOrEmpty()) {
             dao.insertDish(Dish(catId = "hot", name = "宫保鸡丁", description = "Sweet & Spicy", price = 32.0, image = ""))
             dao.insertDish(Dish(catId = "hot", name = "麻婆豆腐", description = "Spicy Tofu", price = 12.0, image = ""))
             dao.insertDish(Dish(catId = "cold", name = "拍黄瓜", description = "Cucumber", price = 8.0, image = ""))
        }
    }
}
