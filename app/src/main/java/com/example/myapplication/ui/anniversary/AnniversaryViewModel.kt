package com.example.myapplication.ui.anniversary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.entity.AnniversaryEvent
import kotlinx.coroutines.launch

class AnniversaryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.anniversaryDao()

    val allEvents: LiveData<List<AnniversaryEvent>> = dao.getAllEvents()

    fun addEvent(event: AnniversaryEvent) = viewModelScope.launch {
        dao.insert(event)
    }
    
    fun deleteEvent(event: AnniversaryEvent) = viewModelScope.launch {
        dao.delete(event)
    }
}
