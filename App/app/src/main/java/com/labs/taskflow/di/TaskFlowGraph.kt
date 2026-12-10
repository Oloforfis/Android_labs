package com.labs.taskflow.di

import com.labs.taskflow.data.InMemoryTaskListService
import com.labs.taskflow.data.InMemoryTaskStorage
import com.labs.taskflow.data.TaskStorage
import com.labs.taskflow.feature.tasklist.TaskListActionExecutor
import com.labs.taskflow.feature.tasklist.TaskListService
import com.labs.taskflow.feature.tasklist.TaskListStateMachine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class TaskFlowGraph {
    val storage: TaskStorage = InMemoryTaskStorage()
    val taskListService: TaskListService = InMemoryTaskListService(storage)
    private val executor = TaskListActionExecutor()

    val taskListMachine by lazy {
        TaskListStateMachine(
            service = taskListService,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            executor = executor
        )
    }
}