package com.labs.taskflow.feature.tasklist

import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import com.labs.taskflow.data.TaskRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeTaskRepository : TaskRepository {
    val slowGate = CompletableDeferred<Unit>()
    var calls = 0
    private val tasks = MutableStateFlow<List<Task>>(emptyList())

    override fun observeTasks(): Flow<List<Task>> = tasks
    override fun findByIdNow(id: String): Task? = tasks.value.firstOrNull { it.id == id }
    override suspend fun getTask(id: String): Task? = findByIdNow(id)
    override suspend fun save(task: Task) {}
    override suspend fun delete(id: String) {}
    override suspend fun loadFromCache(): List<Task> = emptyList()

    override suspend fun refreshFromBackend(): List<Task> {
        val n = ++calls
        if (n == 1) slowGate.await()
        return if (n == 1) listOf(Task("slow", Importance.BASIC, TaskStatus.NEW, "e1", "e0"))
        else listOf(Task("fast", Importance.BASIC, TaskStatus.NEW, "e1", "e0"))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListRaceTest {

    @Test
    fun `second response beats first - stale result ignored`() = runTest {
        val repository = FakeTaskRepository()
        val machine = TaskListStateMachine(repository)

        launch { machine.execute(TaskListAction.LoadRequested) }
        runCurrent()
        launch { machine.execute(TaskListAction.LoadRequested) }
        advanceUntilIdle()

        assertEquals(listOf("fast"), machine.state.value.tasks.map { it.title })

        repository.slowGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf("fast"), machine.state.value.tasks.map { it.title })
        assertEquals(false, machine.state.value.isLoading)
    }
}