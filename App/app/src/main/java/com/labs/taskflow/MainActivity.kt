package com.labs.taskflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.labs.domain.Importance
import com.labs.domain.Task
import com.labs.domain.TaskStatus
import com.labs.taskflow.data.ColorBus
import com.labs.taskflow.data.TaskRepository
import com.labs.taskflow.ui.ColorPickerScreen
import com.labs.taskflow.ui.TaskEditScreen
import com.labs.taskflow.ui.TaskListScreen
import com.labs.taskflow.ui.theme.TaskFlowTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (TaskRepository.tasks.isEmpty()) seedDemoTasks()

        setContent {
            TaskFlowTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        TaskListScreen(
                            tasks = TaskRepository.tasks,
                            onTaskClick = { id ->
                                navController.navigate("edit?taskId=$id") { launchSingleTop = true }
                            },
                            onNewTask = {
                                navController.navigate("edit") { launchSingleTop = true }
                            },
                            onDelete = { id -> TaskRepository.remove(id) }
                        )
                    }
                    composable(
                        route = "edit?taskId={taskId}",
                        arguments = listOf(navArgument("taskId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        })
                    ) { entry ->
                        TaskEditScreen(
                            taskId = entry.arguments?.getString("taskId"),
                            onDone = { navController.popBackStack() },
                            onPickColor = { argb ->
                                navController.navigate("colorPicker?argb=$argb") { launchSingleTop = true }
                            }
                        )
                    }
                    composable(
                        route = "colorPicker?argb={argb}",
                        arguments = listOf(navArgument("argb") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }),
                        enterTransition = { slideInVertically(initialOffsetY = { it }) + fadeIn() },
                        exitTransition = { fadeOut() },
                        popEnterTransition = { fadeIn() },
                        popExitTransition = { slideOutVertically(targetOffsetY = { it }) + fadeOut() }
                    ) { entry ->
                        val argb = entry.arguments?.getLong("argb") ?: -1L
                        ColorPickerScreen(
                            initialColor = if (argb == -1L) Color.White else Color(argb.toInt()),
                            onDone = { color ->
                                ColorBus.argb = color.toArgb().toLong()
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun seedDemoTasks() {
        TaskRepository.save(
            Task(
                title = "Prepare report",
                importance = Importance.CRITICAL,
                status = TaskStatus.NEW,
                assigneeId = "emp-1",
                createdBy = "emp-0",
                deadline = LocalDate.now().plusDays(1)
            )
        )
        TaskRepository.save(
            Task(
                title = "Buy milk",
                importance = Importance.LOW,
                status = TaskStatus.NEW,
                assigneeId = "emp-1",
                createdBy = "emp-0"
            )
        )
        TaskRepository.save(
            Task(
                title = "Done task with long description",
                importance = Importance.BASIC,
                status = TaskStatus.DONE,
                assigneeId = "emp-2",
                createdBy = "emp-0",
                description = "This row has a long description to verify that " +
                        "the row height grows with its content instead of being " +
                        "clipped or padded by a fixed modifier."
            )
        )
    }
}
