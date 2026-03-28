package com.smarttodo.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.smarttodo.app.data.models.Todo
import java.util.Date

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY dueDate ASC, priority DESC, createdAt DESC")
    fun getAllTodos(): LiveData<List<Todo>>

    @Query("SELECT * FROM todos WHERE isCompleted = 0 ORDER BY dueDate ASC, priority DESC")
    fun getActiveTodos(): LiveData<List<Todo>>

    @Query("SELECT * FROM todos WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedTodos(): LiveData<List<Todo>>

    @Query("SELECT * FROM todos WHERE id = :todoId")
    suspend fun getTodoById(todoId: Long): Todo?

    @Query("SELECT * FROM todos WHERE phoneNumber IS NOT NULL AND phoneNumber != ''")
    suspend fun getTodosWithPhoneNumbers(): List<Todo>

    @Query("SELECT * FROM todos WHERE phoneCallRecordingPath IS NOT NULL")
    suspend fun getTodosWithRecordings(): List<Todo>

    @Insert
    suspend fun insert(todo: Todo): Long

    @Insert
    suspend fun insertAll(todos: List<Todo>)

    @Update
    suspend fun update(todo: Todo)

    @Delete
    suspend fun delete(todo: Todo)

    @Query("UPDATE todos SET isCompleted = 1 WHERE id = :todoId")
    suspend fun markAsCompleted(todoId: Long)

    @Query("UPDATE todos SET isCompleted = 0 WHERE id = :todoId")
    suspend fun markAsActive(todoId: Long)

    @Query("UPDATE todos SET syncedWithCalendar = 1, calendarEventId = :eventId WHERE id = :todoId")
    suspend fun markCalendarSynced(todoId: Long, eventId: String)

    @Query("UPDATE todos SET syncedWithDrive = 1, driveFileId = :fileId WHERE id = :todoId")
    suspend fun markDriveSynced(todoId: Long, fileId: String)

    @Query("DELETE FROM todos")
    suspend fun deleteAll()

    @Query("SELECT * FROM todos WHERE dueDate BETWEEN :startDate AND :endDate")
    suspend fun getTodosInDateRange(startDate: Date, endDate: Date): List<Todo>
}
