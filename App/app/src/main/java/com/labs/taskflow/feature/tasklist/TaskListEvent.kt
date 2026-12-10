package com.labs.taskflow.feature.tasklist

sealed interface TaskListEvent {
    data class Error(val message: String) : TaskListEvent
}