package com.labs.taskflow.data

import com.labs.taskflow.feature.tasklist.TaskListService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.labs.domain.Task

class InMemoryTaskListService(private val storage: TaskStorage) : TaskListService {
    override suspend fun loadTasks(): List<Task> = withContext(Dispatchers.IO) {
        storage.tasks
    }

    override suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        storage.remove(id)
    }
}