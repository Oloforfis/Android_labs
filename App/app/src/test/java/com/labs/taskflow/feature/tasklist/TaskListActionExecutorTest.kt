package com.labs.taskflow.feature.tasklist

import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskListActionExecutorTest {

    private val executor = TaskListActionExecutor()

    private fun task(title: String) =
        Task(title, Importance.BASIC, TaskStatus.NEW, "e1", "e0")

    @Test
    fun `LoadRequested turns on loading and bumps request id`() {
        val state = executor.reduce(TaskListState(), TaskListAction.LoadRequested)

        assertTrue(state.isLoading)
        assertEquals(1, state.lastRequestId)
    }

    @Test
    fun `TasksLoaded replaces tasks and stops loading`() {
        var state = executor.reduce(TaskListState(), TaskListAction.LoadRequested)
        state = executor.reduce(state, TaskListAction.TasksLoaded(1, listOf(task("A"))))

        assertFalse(state.isLoading)
        assertEquals(listOf("A"), state.tasks.map { it.title })
    }

    @Test
    fun `response older than current request is ignored`() {
        var state = executor.reduce(TaskListState(), TaskListAction.LoadRequested)
        state = executor.reduce(state, TaskListAction.LoadRequested)

        state = executor.reduce(state, TaskListAction.TasksLoaded(1, listOf(task("slow"))))

        assertEquals(0, state.tasks.size)
        assertTrue(state.isLoading)

        state = executor.reduce(state, TaskListAction.TasksLoaded(2, listOf(task("fast"))))

        assertEquals(listOf("fast"), state.tasks.map { it.title })
        assertFalse(state.isLoading)
    }

    @Test
    fun `TasksUpdated replaces tasks unconditionally`() {
        val state = executor.reduce(TaskListState(), TaskListAction.TasksUpdated(listOf(task("A"))))

        assertEquals(listOf("A"), state.tasks.map { it.title })
        assertEquals(null, state.error)
    }
}