package com.labs.taskflow.feature.tasklist

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import com.labs.taskflow.data.TaskRepository

class TaskListStateMachine(
    private val repository: TaskRepository,
    private val executor: TaskListActionExecutor = TaskListActionExecutor()
) {
    private val _state = MutableStateFlow(TaskListState())
    val state: StateFlow<TaskListState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TaskListEvent>()
    val events: SharedFlow<TaskListEvent> = _events.asSharedFlow()

    suspend fun execute(action: TaskListAction) {
        _state.value = executor.reduce(_state.value, action)
        when (action) {
            is TaskListAction.LoadRequested -> refresh(_state.value.lastRequestId)
            is TaskListAction.DeleteRequested -> delete(_state.value.lastRequestId, action.taskId)
            is TaskListAction.TasksLoaded,
            is TaskListAction.TasksUpdated,
            is TaskListAction.TaskDeleted,
            is TaskListAction.LoadFailed,
            is TaskListAction.DeleteFailed -> Unit
        }
    }

    private suspend fun refresh(requestId: Int) {
        try {
            execute(TaskListAction.TasksUpdated(repository.loadFromCache()))
            val remote = repository.refreshFromBackend()
            execute(TaskListAction.TasksLoaded(requestId, remote))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            execute(TaskListAction.LoadFailed(requestId, e.message ?: "Неизвестная ошибка"))
            _events.emit(TaskListEvent.Error("Не удалось обновить задачи"))
        }
    }

    private suspend fun delete(requestId: Int, taskId: String) {
        try {
            repository.delete(taskId)
            execute(TaskListAction.TaskDeleted(requestId, taskId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            execute(TaskListAction.DeleteFailed(requestId, e.message ?: "Неизвестная ошибка"))
            _events.emit(TaskListEvent.Error("Не удалось удалить задачу"))
        }
    }
}