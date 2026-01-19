package com.example.myapplication.ui.health

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.entity.UserProfile
import com.example.myapplication.data.entity.WeightRecord
import com.example.myapplication.utils.DateUtils
import kotlinx.coroutines.launch
import java.util.Calendar

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).healthDao()

    private val _currentUser = MutableLiveData("user1")
    val currentUser: LiveData<String> = _currentUser

    fun getRecords(userId: String): LiveData<List<WeightRecord>> = dao.getRecords(userId)

    fun addRecord(weight: Double, status: String) = viewModelScope.launch {
        val userId = _currentUser.value ?: "user1"
        val record = WeightRecord(
            userId = userId,
            date = DateUtils.todayStr(),
            weight = weight,
            status = status
        )
        // Check if exists for today -> delete first (simple overwrite logic)
        dao.deleteRecord(userId, DateUtils.todayStr())
        dao.insertRecord(record)
    }

    fun switchUser() {
        val newUser = if (_currentUser.value == "user1") "user2" else "user1"
        _currentUser.value = newUser
    }

    fun calculateBmi(weight: Double, heightCm: Double): Double {
        val h = heightCm / 100.0
        return weight / (h * h)
    }
}
