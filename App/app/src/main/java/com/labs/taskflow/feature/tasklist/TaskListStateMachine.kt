package com.labs.taskflow.feature.tasklist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TaskListStateMachine(
    private val service: TaskListService,
    private val scope: CoroutineScope,
    private val executor: TaskListActionExecutor
) {
    var state by mutableStateOf(TaskListState())
        private set

    fun execute(action: TaskListAction) {
        state = executor.reduce(state, action)
        when (action) {
            is TaskListAction.LoadRequested -> load(state.lastRequestId)
            is TaskListAction.DeleteRequested -> delete(state.lastRequestId, action.taskId)
            is TaskListAction.TasksLoaded,
            is TaskListAction.TaskDeleted,
            is TaskListAction.LoadFailed,
            is TaskListAction.DeleteFailed -> Unit
        }
    }

    private fun load(requestId: Int) {
        scope.launch {
            try {
                execute(TaskListAction.TasksLoaded(requestId, service.loadTasks()))
            } catch (e: Exception) {
                execute(TaskListAction.LoadFailed(requestId, e.message ?: "Неизвестная ошибка"))
            }
        }
    }

    private fun delete(requestId: Int, taskId: String) {
        scope.launch {
            try {
                service.deleteTask(taskId)
                execute(TaskListAction.TaskDeleted(requestId, taskId))
            } catch (e: Exception) {
                execute(TaskListAction.DeleteFailed(requestId, e.message ?: "Неизвестная ошибка"))
            }
        }
    }
}