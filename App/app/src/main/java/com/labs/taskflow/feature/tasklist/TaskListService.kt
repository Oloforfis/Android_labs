package com.labs.taskflow.feature.tasklist

import com.labs.domain.Task

interface TaskListService {
    suspend fun loadTasks(): List<Task>
    suspend fun deleteTask(id: String)
}