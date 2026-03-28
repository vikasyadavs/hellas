package com.smarttodo.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: Date? = null,
    val priority: Int = 0, // 0: Low, 1: Medium, 2: High
    val phoneNumber: String? = null,
    val phoneCallRecordingPath: String? = null,
    val calendarEventId: String? = null,
    val driveFileId: String? = null,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val syncedWithCalendar: Boolean = false,
    val syncedWithDrive: Boolean = false
)
