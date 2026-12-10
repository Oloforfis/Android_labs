package com.labs.taskflow.data

import com.labs.domain.Task
import com.labs.domain.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun loadFromCache(): List<Task>
    suspend fun getTask(id: String): Task?
    fun findByIdNow(id: String): Task?
    suspend fun save(task: Task)
    suspend fun delete(id: String)
    suspend fun sync(): List<Task>
}

class SyncingTaskRepository(
    private val cache: TaskCache,
    private val api: TodoApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    override fun observeTasks(): Flow<List<Task>> = _tasks.asStateFlow()
    override fun findByIdNow(id: String): Task? = _tasks.value.firstOrNull { it.id == id }
    override suspend fun getTask(id: String): Task? = findByIdNow(id) ?: cache.byId(id)

    private val mutex = Mutex()
    private var revision = 0L
    private val meta = mutableMapOf<String, ObjectMeta>()

    override suspend fun loadFromCache(): List<Task> = mutex.withLock { loadFromCacheUnsafe() }

    override suspend fun save(task: Task) = mutex.withLock {
        meta[task.id] = ObjectMeta(
            createdAt = meta[task.id]?.createdAt ?: nowSeconds(),
            changedAt = nowSeconds(),
            lastUpdatedBy = DEVICE_ID
        )
        _tasks.value = _tasks.value.filterNot { it.id == task.id } + task
        cache.save(task)
    }

    override suspend fun delete(id: String) = mutex.withLock {
        meta.remove(id)
        _tasks.value = _tasks.value.filterNot { it.id == id }
        cache.remove(id)
    }

    override suspend fun sync(): List<Task> = mutex.withLock {
        if (revision == 0L) {
            loadFromCacheUnsafe()
            val remote = api.getAll()
            revision = remote.revision
            absorbRemote(remote.objects)
        }
        try {
            val toSend = _tasks.value.map { task ->
                task.toStorageObject(meta[task.id] ?: freshMeta())
            }
            val response = api.sync(revision, SyncRequest(toSend))
            revision = response.revision
            applyPatchResults(response.results)
            cache.saveAll(_tasks.value)
            _tasks.value
        } catch (e: HttpException) {
            if (e.code() == 400) resolveUnsynced()
            else throw e
        }
    }

    private suspend fun absorbRemote(remote: List<StorageObject>) {
        for (obj in remote) {
            val serverTask = obj.toTask() ?: continue
            val local = _tasks.value.firstOrNull { it.id == obj.id }
            val sameContent = local != null && local.json.toString() == obj.payload.toString()
            if (local == null || sameContent) {
                meta[obj.id] = ObjectMeta(obj.createdAt, obj.changedAt, obj.lastUpdatedBy)
                _tasks.value = _tasks.value.filterNot { it.id == obj.id } + serverTask
            } else {
                meta[obj.id] = ObjectMeta(nowSeconds(), nowSeconds(), DEVICE_ID)
            }
        }
        cache.saveAll(_tasks.value)
    }

    private fun applyPatchResults(results: List<PatchResultItem>) {
        var updated = _tasks.value
        for (item in results) {
            when {
                item.obj != null -> {
                    item.obj.toTask()?.let { task ->
                        meta[item.obj.id] = ObjectMeta(item.obj.createdAt, item.obj.changedAt, item.obj.lastUpdatedBy)
                        updated = updated.filterNot { it.id == item.obj.id } + task
                    }
                }
                else -> {
                    meta.remove(item.id)
                    updated = updated.filterNot { it.id == item.id }
                }
            }
        }
        updated = updated.filterNot { task -> results.any { it.id == task.id && it.action == "removed" } }
        _tasks.value = updated
    }

    private suspend fun resolveUnsynced(): List<Task> {
        val remote = api.getAll()
        revision = remote.revision
        absorbRemote(remote.objects)
        val toSend = _tasks.value.map { it.toStorageObject(meta[it.id] ?: freshMeta()) }
        val response = api.sync(revision, SyncRequest(toSend))
        revision = response.revision
        applyPatchResults(response.results)
        cache.saveAll(_tasks.value)
        return _tasks.value
    }

    private suspend fun loadFromCacheUnsafe(): List<Task> {
        if (_tasks.value.isEmpty()) {
            val local = cache.loadAll()
            if (local.isNotEmpty()) _tasks.value = local
        }
        return _tasks.value
    }

    private fun freshMeta() = ObjectMeta(nowSeconds(), nowSeconds(), DEVICE_ID)
    private fun nowSeconds(): Long = System.currentTimeMillis() / 1000

    companion object {
        private const val DEVICE_ID = "android-taskflow"
    }
}