package com.labs.taskflow.feature.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.taskflow.data.TaskRepository
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TaskListViewModel(
    private val machine: TaskListStateMachine,
    private val repository: TaskRepository
) : ViewModel() {
    val state: StateFlow<TaskListState> = machine.state
    val events: SharedFlow<TaskListEvent> = machine.events

    init {
        viewModelScope.launch { machine.execute(TaskListAction.LoadRequested) }
        viewModelScope.launch {
            repository.observeTasks().collect { machine.execute(TaskListAction.TasksUpdated(it)) }
        }
    }

    fun onAction(action: TaskListAction) {
        viewModelScope.launch { machine.execute(action) }
    }
}