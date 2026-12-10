package com.labs.taskflow.data

import androidx.compose.runtime.mutableStateListOf
import com.labs.domain.Task

class InMemoryTaskStorage : TaskStorage {
    override val tasks: List<Task>
        field = mutableStateListOf<Task>()

    override fun byId(id: String): Task? = tasks.firstOrNull { it.id == id }

    override fun save(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task else tasks.add(task)
    }

    override fun remove(id: String) {
        tasks.removeAll { it.id == id }
    }
}