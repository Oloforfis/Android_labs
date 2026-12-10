package com.labs.taskflow

import android.os.Bundle
import android.util.Log
import com.labs.domain.Task
import com.labs.domain.TaskFileStorage
import com.labs.domain.Importance
import com.labs.domain.TaskStatus
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.labs.taskflow.ui.theme.TaskFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val storage = TaskFileStorage()
        val file = File(filesDir, "tasks.json") // личная папка приложения

        storage.add(
            Task(
                title = "Prepare report",
                importance = Importance.CRITICAL,
                status = TaskStatus.NEW,
                assigneeId = "emp-1",
                createdBy = "emp-0"
            )
        )
        storage.save(file)
        storage.load(file)
        Log.i("MainActivity", "loaded: ${storage.all.size}")
        setContent {
            TaskFlowTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TaskFlowTheme {
        Greeting("Android")
    }
}