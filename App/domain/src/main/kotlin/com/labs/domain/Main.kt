package com.labs.domain

import java.io.File
import java.time.LocalDate
import org.json.JSONObject
import java.util.UUID

fun main() {
    val task = Task(
        title = "Prepare report",
        importance = Importance.CRITICAL,
        status = TaskStatus.NEW,
        assigneeId = "emp-1",
        createdBy = "emp-0",
        deadline = LocalDate.of(2026, 12, 30)
    )
    val parsed = Task.parse(task.json)
    println("Round-trip test (expected true): ${parsed == task}")

    println("Broken JSON (expected null): ${Task.parse(JSONObject("{}"))}")

    val storage = TaskFileStorage()
    storage.add(task)
    storage.add(task.copy(id = UUID.randomUUID().toString(), title = "Second task"))
    storage.add(task.copy(id = UUID.randomUUID().toString(), title = "Third", deadline = null))
    println("Removed first (expected true): ${storage.deleteById(task.id)}")

    val file = File("tasks.json")
    storage.save(file)
    val restored = TaskFileStorage().apply { load(file) }
    println("Tasks after load: ${restored.all.size}")
    restored.all.forEach(::println)
}
