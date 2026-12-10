package com.labs.taskflow.data

import com.labs.domain.Task
import com.labs.domain.TaskFileStorage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface TaskCache {
    suspend fun loadAll(): List<Task>
    suspend fun saveAll(tasks: List<Task>)
    suspend fun byId(id: String): Task?
    suspend fun save(task: Task)
    suspend fun remove(id: String)
}

class FileTaskCache(
    private val fileStorage: TaskFileStorage,
    private val file: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TaskCache {
    override suspend fun loadAll(): List<Task> = withContext(ioDispatcher) {
        fileStorage.load(file)
        fileStorage.all
    }

    override suspend fun saveAll(tasks: List<Task>) = withContext(ioDispatcher) {
        fileStorage.replaceAll(tasks)
        fileStorage.save(file)
    }

    override suspend fun byId(id: String): Task? = withContext(ioDispatcher) {
        fileStorage.all.firstOrNull { it.id == id }
    }

    override suspend fun save(task: Task) = withContext(ioDispatcher) {
        val merged = fileStorage.all.filterNot { it.id == task.id } + task
        fileStorage.replaceAll(merged)
        fileStorage.save(file)
    }

    override suspend fun remove(id: String) = withContext(ioDispatcher) {
        fileStorage.deleteById(id)
        fileStorage.save(file)
    }
}