package com.labs.domain

import org.json.JSONArray
import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException

class TaskFileStorage {
    private val log = LoggerFactory.getLogger(TaskFileStorage::class.java)
    private val tasks = mutableListOf<Task>()

    val all: List<Task>
        get() = tasks.toList()

    fun add(task: Task) {
        tasks.add(task)
        log.info("add: id={}, title={}", task.id, task.title)
    }

    fun replaceAll(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        log.info("replaceAll: {} tasks", newTasks.size)
    }

    fun deleteById(id: String): Boolean {
        val removed = tasks.removeAll { it.id == id }
        log.info("deleteById: id={}, removed={}", id, removed)
        return removed
    }

    fun save(file: File) {
        log.info("save: start, {} tasks", tasks.size)
        try {
            val array = JSONArray()
            tasks.forEach { array.put(it.json) }
            file.writeText(array.toString(2))
            log.info("save: done, {} bytes", file.length())
        } catch (e: IOException) {
            log.error("save: failed", e)
        }
    }

    fun load(file: File) {
        if (!file.exists()) {
            log.warn("load: file does not exist, returning empty storage")
            return
        }
        try {
            val array = JSONArray(file.readText())
            val loaded = mutableListOf<Task>()
            for (i in 0 until array.length()) {
                val parsed = Task.parse(array.getJSONObject(i))
                if (parsed != null) loaded.add(parsed)
            }
            tasks.clear()
            tasks.addAll(loaded)
            log.info("load: {} tasks restored", loaded.size)
        } catch (e: IOException) {
            log.error("load: failed", e)
        }
    }
}
