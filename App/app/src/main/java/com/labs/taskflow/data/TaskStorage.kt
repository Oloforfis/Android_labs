package com.labs.taskflow.data

import com.labs.domain.Task

interface TaskStorage {
    val tasks: List<Task>
    fun byId(id: String): Task?
    fun save(task: Task)
    fun remove(id: String)
}