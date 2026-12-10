package com.labs.domain

import java.time.LocalDate
import java.util.UUID

enum class Importance { LOW, BASIC, CRITICAL }

enum class TaskStatus { NEW, IN_PROGRESS, DONE }

data class AttachmentMeta(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class Task(
    val title: String,
    val importance: Importance,
    val status: TaskStatus,
    val assigneeId: String,
    val createdBy: String,
    val id: String = UUID.randomUUID().toString(),
    val description: String? = null,
    val deadline: LocalDate? = null,
    val attachment: AttachmentMeta? = null,
    val colorArgb: Long? = null
) {
    companion object
}
