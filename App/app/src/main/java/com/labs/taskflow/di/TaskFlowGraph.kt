package com.labs.taskflow.di

import com.labs.domain.TaskFileStorage
import com.labs.taskflow.data.*
import com.labs.taskflow.feature.tasklist.TaskListActionExecutor
import com.labs.taskflow.feature.tasklist.TaskListStateMachine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class TaskFlowGraph(context: android.content.Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val cache: TaskCache = FileTaskCache(TaskFileStorage(), File(context.filesDir, "tasks.json"))

    // Bearer-токен из Telegram @mrdekk — вставь сюда; в репозиторий не выкладывать
    private val token = ""

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(token))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://hive.mrdekk.ru/todo/")
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: TodoApi = retrofit.create(TodoApi::class.java)
    val taskRepository: TaskRepository = SyncingTaskRepository(cache, api)

    private val executor = TaskListActionExecutor()
    val taskListMachine = TaskListStateMachine(taskRepository, executor)
}