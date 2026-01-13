package com.example.smartpantry.utils

import android.content.res.ColorStateList
import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object Formatters {

    fun formatDateSimple(expiryMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(expiryMillis))
    }

    fun formatDaysLeft(expiryMillis: Long): String {
        val days = calculateDaysUntil(expiryMillis)
        return when {
            days < 0 -> "Expired"
            days == 0L -> "Expires Today"
            days == 1L -> "Expires Tomorrow"
            else -> "$days days left"
        }
    }

    fun getExpiryStatusColor(expiryMillis: Long): Int {
        val days = calculateDaysUntil(expiryMillis)
        return when {
            days < 0 -> Color.parseColor("#D32F2F")
            days == 0L -> Color.parseColor("#E65100")
            days <= 3L -> Color.parseColor("#F57F17")
            else -> Color.parseColor("#757575")
        }
    }

    private fun calculateDaysUntil(expiryMillis: Long): Long {
        val now = Calendar.getInstance()
        val expiry = Calendar.getInstance().apply { timeInMillis = expiryMillis }

        now.set(Calendar.HOUR_OF_DAY, 0)
        now.set(Calendar.MINUTE, 0)
        now.set(Calendar.SECOND, 0)
        now.set(Calendar.MILLISECOND, 0)

        expiry.set(Calendar.HOUR_OF_DAY, 0)
        expiry.set(Calendar.MINUTE, 0)
        expiry.set(Calendar.SECOND, 0)
        expiry.set(Calendar.MILLISECOND, 0)

        val diffMillis = expiry.timeInMillis - now.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMillis)
    }
}