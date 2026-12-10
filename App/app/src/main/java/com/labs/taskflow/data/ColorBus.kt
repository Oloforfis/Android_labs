package com.labs.taskflow.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ColorBus {
    var argb: Long? by mutableStateOf(null)
}