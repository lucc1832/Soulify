package com.example.myapplication.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CityRepository {
    private val _addedCities = MutableStateFlow<List<String>>(listOf())
    val addedCities: StateFlow<List<String>> = _addedCities.asStateFlow()

    private val _currentCity = MutableStateFlow<String>("")
    val currentCity: StateFlow<String> = _currentCity.asStateFlow()

    fun setCurrentCity(city: String) {
        _currentCity.value = city
    }

    fun addCity(cityName: String) {
        val currentList = _addedCities.value.toMutableList()
        if (!currentList.contains(cityName)) {
            currentList.add(0, cityName)
            _addedCities.value = currentList
        }
    }

    fun removeCity(cityName: String) {
        val currentList = _addedCities.value.toMutableList()
        currentList.remove(cityName)
        _addedCities.value = currentList
    }

    fun removeCities(cityNames: List<String>) {
        val currentList = _addedCities.value.toMutableList()
        currentList.removeAll(cityNames)
        _addedCities.value = currentList
    }
    
    fun setCities(cities: List<String>) {
        _addedCities.value = cities
    }
}
