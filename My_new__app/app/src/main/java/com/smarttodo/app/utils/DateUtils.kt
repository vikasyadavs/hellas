package com.smarttodo.app.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val displayFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    private val calendarFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    private val driveFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun formatDate(date: Date): String {
        return displayFormat.format(date)
    }

    fun toCalendarString(date: Date): String {
        return calendarFormat.format(date)
    }

    fun toDriveString(date: Date): String {
        return driveFormat.format(date)
    }

    fun getStartOfDay(date: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }

    fun getEndOfDay(date: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.time
    }

    fun isToday(date: Date): Boolean {
        val today = Calendar.getInstance()
        val todoDate = Calendar.getInstance()
        todoDate.time = date
        return today.get(Calendar.YEAR) == todoDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == todoDate.get(Calendar.DAY_OF_YEAR)
    }

    fun isOverdue(date: Date): Boolean {
        return date.before(Date()) && !isToday(date)
    }
}
