package com.labs.taskflow.feature.tasklist

import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskListRaceTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `machine delivers fresh response to state`() = runTest {
        val service = object : TaskListService {
            override suspend fun loadTasks(): List<Task> =
                listOf(Task("fast", Importance.BASIC, TaskStatus.NEW, "e1", "e0"))
            override suspend fun deleteTask(id: String) {}
        }
        val machine = TaskListStateMachine(service, this, TaskListActionExecutor())

        machine.execute(TaskListAction.LoadRequested)
        advanceUntilIdle()

        assertEquals(1, machine.state.tasks.size)
        assertEquals(false, machine.state.isLoading)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `second response beats first - stale result ignored`() = runTest {
        val slowGate = CompletableDeferred<Unit>()
        var calls = 0
        val service = object : TaskListService {
            override suspend fun loadTasks(): List<Task> {
                val n = ++calls
                return if (n == 1) {
                    slowGate.await()
                    listOf(Task("slow", Importance.BASIC, TaskStatus.NEW, "e1", "e0"))
                } else {
                    listOf(Task("fast", Importance.BASIC, TaskStatus.NEW, "e1", "e0"))
                }
            }
            override suspend fun deleteTask(id: String) {}
        }
        val machine = TaskListStateMachine(service, this, TaskListActionExecutor())

        machine.execute(TaskListAction.LoadRequested)
        advanceUntilIdle()
        machine.execute(TaskListAction.LoadRequested)
        advanceUntilIdle()

        assertEquals(listOf("fast"), machine.state.tasks.map { it.title })

        slowGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf("fast"), machine.state.tasks.map { it.title })
    }
}