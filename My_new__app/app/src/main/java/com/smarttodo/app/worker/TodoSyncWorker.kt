package com.smarttodo.app.worker

import android.content.Context
import androidx.work.*
import com.smarttodo.app.data.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class TodoSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository: TodoRepository = TodoRepository.getInstance(applicationContext)

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            syncTodos()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun syncTodos() {
        // Get todos that need calendaring
        // Sync them with Calendar API if user is signed in
        // Get todos that need Drive save
        // Sync them with Drive API
    }

    companion object {
        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = PeriodicWorkRequestBuilder<TodoSyncWorker>(
                15, TimeUnit.MINUTES  // Minimum interval
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "todo_sync_work",
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
        }
    }
}
