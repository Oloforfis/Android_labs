package com.labs.taskflow.di

import android.content.Context
import com.labs.domain.TaskFileStorage
import com.labs.taskflow.data.FakeTaskApi
import com.labs.taskflow.data.FileTaskCache
import com.labs.taskflow.data.TaskApi
import com.labs.taskflow.data.TaskCache
import com.labs.taskflow.data.TaskRepository
import com.labs.taskflow.data.TaskRepositoryImpl
import com.labs.taskflow.feature.tasklist.TaskListActionExecutor
import com.labs.taskflow.feature.tasklist.TaskListStateMachine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

class TaskFlowGraph(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val tasksFile = File(context.filesDir, "tasks.json")
    val cache: TaskCache = FileTaskCache(TaskFileStorage(), tasksFile)
    val api: TaskApi = FakeTaskApi(File(context.filesDir, "fake_server_state.json"))
    val taskRepository: TaskRepository = TaskRepositoryImpl(cache, api)

    private val executor = TaskListActionExecutor()
    val taskListMachine = TaskListStateMachine(taskRepository, executor)
}