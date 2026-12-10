package com.labs.taskflow.feature.tasklist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")

@Composable
fun TaskListScreen(
    viewModel: TaskListViewModel,
    onTaskClick: (String) -> Unit,
    onNewTask: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.onAction(TaskListAction.LoadRequested) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) { is TaskListEvent.Error -> snackbarHostState.showSnackbar(event.message) }
        }
    }

    TaskListView(
        state = state,
        snackbarHostState = snackbarHostState,
        onTaskClick = onTaskClick,
        onNewTask = onNewTask,
        onDelete = { id -> viewModel.onAction(TaskListAction.DeleteRequested(id)) },
        onLoad = { viewModel.onAction(TaskListAction.LoadRequested) }
    )
}

@Composable
fun TaskListView(
    state: TaskListState,
    snackbarHostState: SnackbarHostState,
    onTaskClick: (String) -> Unit,
    onNewTask: () -> Unit,
    onDelete: (String) -> Unit,
    onLoad: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("My tasks") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewTask) {
                Text(
                    "+",
                    fontSize = 28.sp
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.error != null -> Column(
                Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.error)
                Button(onClick = onLoad) { Text("Retry") }
            }

            state.tasks.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("No tasks yet") }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.tasks, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onClick = { onTaskClick(task.id) },
                        onDelete = { onDelete(task.id) })
                }
            }
        }
    }
}


@Composable
fun TaskRow(task: Task, onClick: () -> Unit, onDelete: () -> Unit) {
    val done = task.status == TaskStatus.DONE
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.error)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Delete", color = MaterialTheme.colorScheme.onError)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick)
        ) {
            task.colorArgb?.let { argb ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Color(argb.toInt()))
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 16.dp)
                    .alpha(if (done) 0.4f else 1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (done) TextDecoration.LineThrough else null
                )
                task.description?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyMedium)
                }
                val deadline = task.deadline
                    ?.atStartOfDay(ZoneId.systemDefault())
                    ?.let { Instant.from(it).epochSecond * 1000 }
                Text(
                    text = buildString {
                        append(
                            when (task.importance) {
                                Importance.LOW -> "Low"
                                Importance.BASIC -> "Basic"
                                Importance.CRITICAL -> "Critical"
                            }
                        )
                        if (deadline != null) {
                            append(" · due ")
                            append(
                                Instant.ofEpochMilli(deadline)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate().format(dateFormatter)
                            )
                        }
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskListPreview() {
    TaskListView(
        state = TaskListState(
            tasks = listOf(
                Task("Short", Importance.BASIC, TaskStatus.NEW, "e1", "e0"),
                Task("Done task", Importance.LOW, TaskStatus.DONE, "e2", "e0")
            )
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onTaskClick = {}, onNewTask = {}, onDelete = {}, onLoad = {}
    )
}