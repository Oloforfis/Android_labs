package com.labs.domain

import org.json.JSONArray
import java.io.File

class TaskFileStorage {
    private val tasks = mutableListOf<Task>()

    val all: List<Task>
        get() = tasks.toList()

    fun add(task: Task) {
        tasks.add(task)
    }

    fun deleteById(id: String): Boolean =
        tasks.removeAll { it.id == id }

    fun save(file: File) {
        val array = JSONArray()
        tasks.forEach { array.put(it.json) }
        file.writeText(array.toString(2))
    }

    fun load(file: File) {
        val array = JSONArray(file.readText())
        val loaded = mutableListOf<Task>()
        for (i in 0 until array.length()) {
            val parsed = Task.parse(array.getJSONObject(i))
            if (parsed != null) loaded.add(parsed)
        }
        tasks.clear()
        tasks.addAll(loaded)
    }
}
