package com.labs.taskflow.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.labs.domain.Task

object TaskRepository {
    val tasks = mutableStateListOf<Task>()

    fun byId(id: String): Task? = tasks.firstOrNull { it.id == id }

    fun save(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task else tasks.add(task)
    }

    fun remove(id: String) {
        tasks.removeAll { it.id == id }
    }
}

object ColorBus {
    var argb: Long? by mutableStateOf(null)
}