package com.example.myapplication.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun todayStr(): String {
        return dateFormat.format(Date())
    }

    fun daysBetween(startStr: String, endStr: String = todayStr()): Int {
        try {
            val start = dateFormat.parse(startStr)
            val end = dateFormat.parse(endStr)
            if (start != null && end != null) {
                val diff = end.time - start.time
                return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).toInt()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0
    }
    
    // For Anniversary
    fun calcEventDays(eventDateStr: String): Int {
         try {
            val eventDate = dateFormat.parse(eventDateStr) ?: return 0
            val today = dateFormat.parse(todayStr()) ?: return 0
            
            val diff = eventDate.time - today.time
            return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).toInt()
        } catch (e: Exception) {
            return 0
        }
    }
}
