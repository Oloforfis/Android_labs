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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labs.domain.Importance
import com.labs.taskflow.ui.theme.TaskFlowTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.statusBarsPadding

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
fun TaskEditScreen() {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var deadlineMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var isDone by rememberSaveable { mutableStateOf(false) }
    var selectedColor by rememberSaveable(stateSaver = colorSaver) { mutableStateOf(Color.White) }
    var importance by rememberSaveable { mutableStateOf(Importance.BASIC) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    if (showColorPicker) {
        ColorPickerScreen(
            initialColor = selectedColor,
            onDone = { selectedColor = it; showColorPicker = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TaskCard(
                title = title.ifBlank { "Новая задача" },
                importance = importance,
                isDone = isDone,
                color = selectedColor
            )
            TaskTextField(value = title, onValueChange = { title = it }, label = "Название")
            TaskTextField(value = description, onValueChange = { description = it }, label = "Описание")
            DeadlineRow(deadlineMillis = deadlineMillis, onDeadlineChange = { deadlineMillis = it })
            DoneToggle(isDone = isDone, onCheckedChange = { isDone = it })
            ColorPickerRow(
                selected = selectedColor,
                onColorSelected = { selectedColor = it },
                onCustomColorClick = { showColorPicker = true }
            )
            ImportanceRow(selected = importance, onSelect = { importance = it })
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
                    Importance.LOW -> "Маловажно"
                    Importance.BASIC -> "Обычно"
                    Importance.CRITICAL -> "Срочно"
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
fun DeadlineRow(deadlineMillis: Long?, onDeadlineChange: (Long?) -> Unit, modifier: Modifier = Modifier) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = deadlineMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = { onDeadlineChange(state.selectedDateMillis); showPicker = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Отмена") } }
        ) {
            DatePicker(state = state)
        }
    }
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Дедлайн", style = MaterialTheme.typography.labelSmall)
            Text(
                text = deadlineMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().format(dateFormatter)
                } ?: "Не выбран",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Button(onClick = { showPicker = true }) { Text("Выбрать дату") }
    }
}

@Composable
fun DoneToggle(isDone: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = isDone, onCheckedChange = onCheckedChange)
        Text("Дело сделано")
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
        Text("Цвет", style = MaterialTheme.typography.labelSmall)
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
                .clickable { onCustomColorClick() }
                .background(
                    brush = if (selected in presetColors) SolidColor(Color.White) else SolidColor(
                        selected
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("🎨", fontSize = 16.sp)
        }
    }
}

@Composable
fun ImportanceRow(selected: Importance, onSelect: (Importance) -> Unit, modifier: Modifier = Modifier) {
    val labels = mapOf(
        Importance.LOW to "Маловажно",
        Importance.BASIC to "Обычно",
        Importance.CRITICAL to "Срочно"
    )
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEach { [value, label] ->
            FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, widthDp = 800, heightDp = 360, name = "Landscape")
@Composable
fun TaskEditScreenPreview() {
    TaskFlowTheme {
        TaskEditScreen()
    }
}
