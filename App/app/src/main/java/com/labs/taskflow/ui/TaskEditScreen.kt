package com.labs.taskflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import com.labs.taskflow.data.ColorBus
import com.labs.taskflow.data.TaskStorage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")

private val presetColors = listOf(
    Color(0xFFF44336), Color(0xFFFF9800), Color(0xFFFFEB3B),
    Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFF9C27B0)
)

private val colorSaver = Saver<Color, Long>(
    save = { it.toArgb().toLong() },
    restore = { Color(it.toInt()) }
)

@Composable
fun TaskEditScreen(
    taskId: String?,
    storage: TaskStorage,
    onDone: () -> Unit,
    onPickColor: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialTask = taskId?.let { storage.byId(it) }

    var title by rememberSaveable { mutableStateOf(initialTask?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(initialTask?.description.orEmpty()) }
    var deadlineMillis by rememberSaveable {
        mutableStateOf(initialTask?.deadline?.toEpochDay())
    }
    var isDone by rememberSaveable { mutableStateOf(initialTask?.status == TaskStatus.DONE) }
    var importance by rememberSaveable { mutableStateOf(initialTask?.importance ?: Importance.BASIC) }
    var selectedColor by rememberSaveable(stateSaver = colorSaver) {
        mutableStateOf(initialTask?.colorArgb?.let { Color(it.toInt()) } ?: Color.White)
    }
    val pendingColor = ColorBus.argb
    LaunchedEffect(pendingColor) {
        if (pendingColor != null) {
            selectedColor = Color(pendingColor.toInt())
            ColorBus.argb = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TaskCard(
            title = title.ifBlank { "New task" },
            importance = importance,
            isDone = isDone,
            color = selectedColor
        )
        TaskTextField(value = title, onValueChange = { title = it }, label = "Title")
        TaskTextField(value = description, onValueChange = { description = it }, label = "Description")
        DeadlineRow(deadlineEpochDay = deadlineMillis, onDeadlineChange = { deadlineMillis = it })
        DoneToggle(isDone = isDone, onCheckedChange = { isDone = it })
        ColorPickerRow(
            selected = selectedColor,
            onColorSelected = { selectedColor = it },
            onCustomColorClick = { onPickColor(selectedColor.toArgb().toLong()) }
        )
        ImportanceRow(selected = importance, onSelect = { importance = it })
        Button(
            onClick = {
                val saved = Task(
                    title = title,
                    importance = importance,
                    status = if (isDone) TaskStatus.DONE
                    else initialTask?.status ?: TaskStatus.NEW,
                    assigneeId = initialTask?.assigneeId ?: "emp-1",
                    createdBy = initialTask?.createdBy ?: "emp-0",
                    id = initialTask?.id ?: UUID.randomUUID().toString(),
                    description = description.takeIf { it.isNotBlank() },
                    deadline = deadlineMillis?.let { LocalDate.ofEpochDay(it) },
                    attachment = initialTask?.attachment,
                    colorArgb = selectedColor.takeIf { it != Color.White }?.toArgb()?.toLong()
                )
                storage.save(saved)
                onDone()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}

@Composable
fun TaskCard(title: String, importance: Importance, isDone: Boolean, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDone) Color(0xFF9E9E9E) else color)
            .alpha(if (isDone) 0.6f else 1f)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (isDone) TextDecoration.LineThrough else null
            )
            Text(
                text = when (importance) {
                    Importance.LOW -> "Low"
                    Importance.BASIC -> "Basic"
                    Importance.CRITICAL -> "Critical"
                },
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun TaskTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    )
}

@Composable
fun DeadlineRow(deadlineEpochDay: Long?, onDeadlineChange: (Long?) -> Unit, modifier: Modifier = Modifier) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    if (showPicker) {
        val initialMillis = deadlineEpochDay
            ?.let { LocalDate.ofEpochDay(it).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onDeadlineChange(state.selectedDateMillis?.let { millis ->
                        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
                    })
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = state)
        }
    }
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Deadline", style = MaterialTheme.typography.labelSmall)
            Text(
                text = deadlineEpochDay?.let { LocalDate.ofEpochDay(it).format(dateFormatter) } ?: "Not set",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Button(onClick = { showPicker = true }) { Text("Pick date") }
    }
}

@Composable
fun DoneToggle(isDone: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = isDone, onCheckedChange = onCheckedChange)
        Text("Done")
    }
}

@Composable
fun ColorPickerRow(
    selected: Color,
    onColorSelected: (Color) -> Unit,
    onCustomColorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Color", style = MaterialTheme.typography.labelSmall)
        presetColors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = if (selected == color) 3.dp else 1.dp,
                        color = if (selected == color) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .background(color)
                    .clickable { onColorSelected(color) }
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                .background(if (selected in presetColors) Color.White else selected)
                .clickable(onClick = onCustomColorClick),
            contentAlignment = Alignment.Center
        ) {
            Text("🎨", fontSize = 16.sp)
        }
    }
}

@Composable
fun ImportanceRow(selected: Importance, onSelect: (Importance) -> Unit, modifier: Modifier = Modifier) {
    val labels = mapOf(
        Importance.LOW to "Low",
        Importance.BASIC to "Basic",
        Importance.CRITICAL to "Critical"
    )
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEach { [value, label] ->
            FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
        }
    }
}

private class FakeTaskStorage : TaskStorage {
    override val tasks: List<Task> get() = emptyList()
    override fun byId(id: String): Task? = null
    override fun save(task: Task) {}
    override fun remove(id: String) {}
}

@Preview(showBackground = true)
@Composable
fun TaskEditPreview() {
    TaskEditScreen(taskId = null, storage = FakeTaskStorage(), onDone = {}, onPickColor = {})
}