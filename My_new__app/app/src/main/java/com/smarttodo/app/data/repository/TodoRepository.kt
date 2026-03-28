package com.smarttodo.app.data.repository

import android.app.Application
import androidx.lifecycle.LiveData
import com.smarttodo.app.data.dao.TodoDao
import com.smarttodo.app.data.database.TodoDatabase
import com.smarttodo.app.data.models.Todo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

class TodoRepository private constructor(private val todoDao: TodoDao) {

    val allTodos: LiveData<List<Todo>> = todoDao.getAllTodos()
    val activeTodos: LiveData<List<Todo>> = todoDao.getActiveTodos()
    val completedTodos: LiveData<List<Todo>> = todoDao.getCompletedTodos()

    suspend fun getTodoById(id: Long): Todo? = withContext(Dispatchers.IO) {
        todoDao.getTodoById(id)
    }

    suspend fun insert(todo: Todo): Long = withContext(Dispatchers.IO) {
        todoDao.insert(todo)
    }

    suspend fun insertAll(todos: List<Todo>) = withContext(Dispatchers.IO) {
        todoDao.insertAll(todos)
    }

    suspend fun update(todo: Todo) = withContext(Dispatchers.IO) {
        todo.updatedAt = Date()
        todoDao.update(todo)
    }

    suspend fun delete(todo: Todo) = withContext(Dispatchers.IO) {
        todoDao.delete(todo)
    }

    suspend fun markAsCompleted(id: Long) = withContext(Dispatchers.IO) {
        todoDao.markAsCompleted(id)
    }

    suspend fun markAsActive(id: Long) = withContext(Dispatchers.IO) {
        todoDao.markAsActive(id)
    }

    suspend fun getTodosWithPhoneNumbers(): List<Todo> = withContext(Dispatchers.IO) {
        todoDao.getTodosWithPhoneNumbers()
    }

    suspend fun getTodosWithRecordings(): List<Todo> = withContext(Dispatchers.IO) {
        todoDao.getTodosWithRecordings()
    }

    suspend fun markCalendarSynced(todoId: Long, eventId: String) = withContext(Dispatchers.IO) {
        todoDao.markCalendarSynced(todoId, eventId)
    }

    suspend fun markDriveSynced(todoId: Long, fileId: String) = withContext(Dispatchers.IO) {
        todoDao.markDriveSynced(todoId, fileId)
    }

    companion object {
        @Volatile
        private var INSTANCE: TodoRepository? = null

        fun getInstance(application: Application): TodoRepository {
            return INSTANCE ?: synchronized(this) {
                val database = TodoDatabase.getDatabase(application)
                val instance = TodoRepository(database.todoDao())
                INSTANCE = instance
                instance
            }
        }
    }
}
