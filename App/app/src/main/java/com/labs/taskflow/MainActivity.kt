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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.labs.taskflow.data.ColorBus
import com.labs.taskflow.ui.ColorPickerScreen
import com.labs.taskflow.ui.TaskEditScreen
import com.labs.taskflow.di.TaskFlowApp
import com.labs.taskflow.feature.tasklist.TaskListScreen
import com.labs.taskflow.feature.tasklist.TaskListViewModel
import com.labs.taskflow.ui.theme.TaskFlowTheme
import org.slf4j.LoggerFactory
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val graph = (application as TaskFlowApp).graph

        setContent {
            TaskFlowTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        val viewModel: TaskListViewModel = viewModel(factory = viewModelFactory {
                            initializer { TaskListViewModel(graph.taskListMachine, graph.taskRepository) }
                        })
                        TaskListScreen(
                            viewModel = viewModel,
                            onTaskClick = { id -> navController.navigate("edit?taskId=$id") { launchSingleTop = true } },
                            onNewTask = { navController.navigate("edit") { launchSingleTop = true } }
                        )
                    }
                    composable(
                        route = "edit?taskId={taskId}",
                        arguments = listOf(navArgument("taskId") { type = NavType.StringType; nullable = true; defaultValue = null })
                    ) { entry ->
                        val taskId = entry.arguments?.getString("taskId")
                        TaskEditScreen(
                            taskId = taskId,
                            initialTask = taskId?.let { graph.taskRepository.findByIdNow(it) },
                            onSave = { task ->
                                graph.appScope.launch {
                                    try {
                                        graph.taskRepository.save(task)
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        LoggerFactory.getLogger("TaskEdit").warn("Save failed: {}", e.toString())
                                    }
                                }
                                navController.popBackStack()
                            },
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
}
