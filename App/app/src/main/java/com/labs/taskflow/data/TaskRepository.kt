package com.labs.taskflow.data

import com.labs.domain.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun loadFromCache(): List<Task>
    suspend fun getTask(id: String): Task?
    fun findByIdNow(id: String): Task?
    suspend fun save(task: Task)
    suspend fun delete(id: String)
    suspend fun refreshFromBackend(): List<Task>
}

class TaskRepositoryImpl(
    private val cache: TaskCache,
    private val api: TaskApi
) : TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    private val mutex = Mutex()

    override suspend fun loadFromCache(): List<Task> = mutex.withLock {
        if (_tasks.value.isEmpty()) {
            val local = cache.loadAll()
            if (local.isNotEmpty()) _tasks.value = local
        }
        _tasks.value
    }

    override suspend fun save(task: Task) = mutex.withLock {
        _tasks.value = _tasks.value.filterNot { it.id == task.id } + task
        cache.save(task)
        api.pushTask(task)   // refresh не начнётся, пока push не доехал (или не упал)
    }

    override suspend fun delete(id: String) = mutex.withLock {
        _tasks.value = _tasks.value.filterNot { it.id == id }
        cache.remove(id)
        api.deleteTask(id)
    }

    override suspend fun refreshFromBackend(): List<Task> = mutex.withLock {
        val local = loadFromCacheUnsafe()
        val remote = api.fetchTasks()
        // источник правды — телефон: локальная версия сильнее серверной
        val merged = local + remote.filter { r -> local.none { it.id == r.id } }
        cache.saveAll(merged)
        _tasks.value = merged
        merged
    }

    private suspend fun loadFromCacheUnsafe(): List<Task> {
        if (_tasks.value.isEmpty()) {
            val local = cache.loadAll()
            if (local.isNotEmpty()) _tasks.value = local
        }
        return _tasks.value
    }

    override fun observeTasks(): Flow<List<Task>> = _tasks.asStateFlow()
    override fun findByIdNow(id: String): Task? = _tasks.value.firstOrNull { it.id == id }
    override suspend fun getTask(id: String): Task? = findByIdNow(id) ?: cache.byId(id)
}
