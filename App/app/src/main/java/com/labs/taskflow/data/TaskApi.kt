package com.labs.taskflow.data

import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import com.labs.domain.json
import com.labs.domain.parse
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException
import java.time.LocalDate
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

interface TaskApi {
    suspend fun fetchTasks(): List<Task>
    suspend fun pushTask(task: Task)
    suspend fun deleteTask(id: String)
}

class FakeTaskApi(
    private val stateFile: File,
    private val failOneOutOf: Int = 3
) : TaskApi {
    private val log = LoggerFactory.getLogger(FakeTaskApi::class.java)
    private val server: MutableList<Task> = loadState()

    private fun loadState(): MutableList<Task> {
        if (!stateFile.exists()) {
            log.info("server state file missing — seeding demo tasks")
            return demoTasks().toMutableList()
        }
        return try {
            val array = JSONArray(stateFile.readText())
            val tasks = mutableListOf<Task>()
            for (i in 0 until array.length()) {
                Task.parse(array.getJSONObject(i))?.let { tasks.add(it) }
            }
            log.info("server state restored: {} tasks", tasks.size)
            tasks
        } catch (e: IOException) {
            log.error("server state load failed — seeding demo", e)
            demoTasks().toMutableList()
        }
    }

    private fun persist() {
        try {
            val array = JSONArray()
            server.forEach { array.put(it.json) }
            stateFile.writeText(array.toString(2))
        } catch (e: IOException) {
            log.error("server state save failed", e)
        }
    }

    private fun demoTasks() = listOf(
        Task("Prepare report", Importance.CRITICAL, TaskStatus.NEW, "emp-1", "emp-0",
            deadline = LocalDate.now().plusDays(1)),
        Task("Buy milk", Importance.LOW, TaskStatus.NEW, "emp-1", "emp-0"),
        Task("Done task with long description", Importance.BASIC, TaskStatus.DONE, "emp-2", "emp-0",
            description = "This row has a long description to verify that the row height grows with its content.")
    )

    override suspend fun fetchTasks(): List<Task> {
        delay(600.milliseconds)
        log.info("GET /tasks -> 200, {} items", server.size)
        return server.toList()
    }

    override suspend fun pushTask(task: Task) {
        delay(800.milliseconds)
        log.info("PUT /tasks/{} title={}", task.id, task.title)
        if (Random.nextInt(failOneOutOf) == 0) {
            throw IOException("Не удалось отправить задачу на бэкенд")
        }
        server.removeAll { it.id == task.id }
        server.add(task)
        persist()
    }

    override suspend fun deleteTask(id: String) {
        delay(400.milliseconds)
        log.info("DELETE /tasks/{}", id)
        server.removeAll { it.id == id }
        persist()
    }
}