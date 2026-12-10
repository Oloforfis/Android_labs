package com.labs.taskflow.di

import android.app.Application

class TaskFlowApp : Application() {
    val graph by lazy { TaskFlowGraph(this) }
}