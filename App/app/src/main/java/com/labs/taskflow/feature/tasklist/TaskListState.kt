package com.labs.taskflow.feature.tasklist

import com.labs.domain.Task

data class TaskListState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastRequestId: Int = 0
)