package com.labs.domain

import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

fun Task.Companion.parse(json: JSONObject): Task? {
    val title = json.optString("title").takeIf { it.isNotEmpty() } ?: return null
    val importance = Importance.entries.firstOrNull { it.name == json.optString("importance") } ?: return null
    val status = TaskStatus.entries.firstOrNull { it.name == json.optString("status") } ?: return null
    val assigneeId = json.optString("assigneeId").takeIf { it.isNotEmpty() } ?: return null
    val createdBy = json.optString("createdBy").takeIf { it.isNotEmpty() } ?: return null
    val colorArgb = if (json.has("colorArgb")) json.getLong("colorArgb") else null

    val deadline = if (json.has("deadline")) {
        runCatching { LocalDate.parse(json.getString("deadline")) }.getOrNull() ?: return null
    } else null

    val attachment = json.optJSONObject("attachment")?.let { a ->
        val fileName = a.optString("fileName").takeIf { it.isNotEmpty() } ?: return null
        val mimeType = a.optString("mimeType").takeIf { it.isNotEmpty() } ?: return null
        AttachmentMeta(fileName, mimeType, a.optLong("sizeBytes", 0L))
    }

    return Task(
        title = title,
        importance = importance,
        status = status,
        assigneeId = assigneeId,
        createdBy = createdBy,
        id = json.optString("id").takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString(),
        description = json.optString("description").takeIf { it.isNotEmpty() },
        deadline = deadline,
        attachment = attachment,
        colorArgb = colorArgb
    )
}

val Task.json: JSONObject
    get() = JSONObject().apply {
        put("id", id)
        put("title", title)
        description?.let { put("description", it) }
        deadline?.let { put("deadline", it.toString()) }
        put("importance", importance.name)
        put("status", status.name)
        put("assigneeId", assigneeId)
        put("createdBy", createdBy)
        colorArgb?.let { put("colorArgb", it) }
        attachment?.let {
            put("attachment", JSONObject().apply {
                put("fileName", it.fileName)
                put("mimeType", it.mimeType)
                put("sizeBytes", it.sizeBytes)
            })
        }
    }
