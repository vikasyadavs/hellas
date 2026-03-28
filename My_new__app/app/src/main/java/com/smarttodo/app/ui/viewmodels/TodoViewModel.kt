package com.smarttodo.app.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.smarttodo.app.data.models.Todo
import com.smarttodo.app.data.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TodoRepository = TodoRepository.getInstance(application)

    val allTodos: LiveData<List<Todo>> = repository.allTodos
    val activeTodos: LiveData<List<Todo>> = repository.activeTodos
    val completedTodos: LiveData<List<Todo>> = repository.completedTodos

    private val _showAddDialog = MutableLiveData<Boolean>()
    val showAddDialog: LiveData<Boolean> = _showAddDialog

    private val _editTodo = MutableLiveData<Todo>()
    val editTodo: LiveData<Todo> = _editTodo

    private val _operationSuccess = MutableLiveData<String>()
    val operationSuccess: LiveData<String> = _operationSuccess

    private val _operationError = MutableLiveData<String>()
    val operationError: LiveData<String> = _operationError

    fun createTodo(
        title: String,
        description: String,
        dueDate: Date?,
        priority: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val todo = Todo(
                    title = title.trim(),
                    description = description.trim(),
                    dueDate = dueDate,
                    priority = priority
                )
                repository.insert(todo)
                withContext(Dispatchers.Main) {
                    _operationSuccess.value = "Todo created successfully"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _operationError.value = "Failed to create todo: ${e.message}"
                }
            }
        }
    }

    fun updateTodo(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.update(todo)
                withContext(Dispatchers.Main) {
                    _operationSuccess.value = "Todo updated successfully"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _operationError.value = "Failed to update todo: ${e.message}"
                }
            }
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.delete(todo)
                withContext(Dispatchers.Main) {
                    _operationSuccess.value = "Todo deleted successfully"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _operationError.value = "Failed to delete todo: ${e.message}"
                }
            }
        }
    }

    fun toggleTodoComplete(todo: Todo) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (todo.isCompleted) {
                    repository.markAsActive(todo.id)
                } else {
                    repository.markAsCompleted(todo.id)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _operationError.value = "Failed to update todo status"
                }
            }
        }
    }

    fun getTodoWithPhoneNumbers(): List<Todo> {
        var result = emptyList<Todo>()
        viewModelScope.launch(Dispatchers.IO) {
            result = repository.getTodosWithPhoneNumbers()
        }
        return result
    }

    fun triggerAddDialog() {
        _showAddDialog.value = true
    }

    fun onAddDialogShown() {
        _showAddDialog.value = false
    }

    fun triggerEdit(todo: Todo) {
        _editTodo.value = todo
    }

    fun onEditHandled() {
        _editTodo.value = null
    }

    fun operationHandled() {
        _operationSuccess.value = null
        _operationError.value = null
    }
}
