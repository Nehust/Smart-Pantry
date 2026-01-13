package com.example.smartpantry.utils

import java.util.Calendar

object TimeUtils {
    // Lấy thời gian hiện tại (millis)
    fun nowMillis(): Long = System.currentTimeMillis()

    // Chuyển số ngày thành milliseconds
    fun daysToMillis(days: Int): Long {
        return days * 24 * 60 * 60 * 1000L
    }
    
    // Lấy timestamp của N ngày sau
    fun getFutureDate(daysFromNow: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, daysFromNow)
        return calendar.timeInMillis
    }
}