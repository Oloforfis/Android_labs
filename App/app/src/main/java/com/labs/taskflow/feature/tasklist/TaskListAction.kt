package com.labs.taskflow.feature.tasklist

import com.labs.domain.Task

sealed interface TaskListAction {
    data object LoadRequested : TaskListAction
    data class DeleteRequested(val taskId: String) : TaskListAction

    data class TasksLoaded(val requestId: Int, val tasks: List<Task>) : TaskListAction
    data class TaskDeleted(val requestId: Int, val taskId: String) : TaskListAction
    data class LoadFailed(val requestId: Int, val message: String) : TaskListAction
    data class DeleteFailed(val requestId: Int, val message: String) : TaskListAction

    data class TasksUpdated(val tasks: List<Task>) : TaskListAction
}