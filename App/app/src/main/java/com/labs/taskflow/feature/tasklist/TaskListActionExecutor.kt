package com.labs.taskflow.feature.tasklist

class TaskListActionExecutor {
    fun reduce(state: TaskListState, action: TaskListAction): TaskListState = when (action) {
        is TaskListAction.LoadRequested ->
            state.copy(isLoading = true, error = null, lastRequestId = state.lastRequestId + 1)

        is TaskListAction.DeleteRequested ->
            state.copy(lastRequestId = state.lastRequestId + 1)

        is TaskListAction.TasksLoaded ->
            if (action.requestId < state.lastRequestId) state
            else state.copy(tasks = action.tasks, isLoading = false, error = null)

        is TaskListAction.TaskDeleted ->
            if (action.requestId < state.lastRequestId) state
            else state.copy(tasks = state.tasks.filterNot { it.id == action.taskId })

        is TaskListAction.LoadFailed ->
            if (action.requestId < state.lastRequestId) state
            else state.copy(isLoading = false, error = action.message)

        is TaskListAction.DeleteFailed ->
            if (action.requestId < state.lastRequestId) state
            else state.copy(error = action.message)

        is TaskListAction.TasksUpdated ->
            state.copy(tasks = action.tasks, error = null)
    }
}